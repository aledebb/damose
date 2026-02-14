package it.sapienza.damose.realtimefetch;

import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import it.sapienza.damose.database.statistic.StatisticData;
import it.sapienza.damose.mapview.MapUpdateListener;
import it.sapienza.damose.model.realtime.TripDelay;
import it.sapienza.damose.model.realtime.VehicleInfo;
/**
 * Classe scheduler col compito di fornire alla mappa tutte le informazioni necessarie per la visualizzazione di veicoli, fermate e orari in base a ricerca real time
 */
public class RealTimeScheduler {

    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
    private static boolean isOnline = false;
    private static long timeUpdate;
    private static final int API_CALL = 30;
    private static final int DB_UPDATE = 300;
    private static final List<MapUpdateListener> listeners = new ArrayList<>();

    /**
     * avvia scheduler a 2 threads: uno per il fetching e altro per salvare i trip nel database
     */
    public void start() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                checkConnection();
                if (!isOnline) {
					return;
				}

                List<VehicleInfo> vehiclePos = GTFSFetcher.fetchVehiclePositions();
                List<TripDelay> tripUpdates = GTFSFetcher.fetchTripUpdates();
                RealTimeData.updateData(vehiclePos, tripUpdates);
                timeUpdate = System.currentTimeMillis();
                notifyListeners();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 0, API_CALL, TimeUnit.SECONDS);

        scheduler.scheduleAtFixedRate(() -> {
            try {
                checkConnection();
                if (!isOnline) {
					return;
				}
                List<TripDelay> tripUpdates = GTFSFetcher.fetchTripUpdates();
                StatisticData.loadDelays(tripUpdates);
            } catch (Exception e) {
                System.err.println("Errore caricamento dati in database: " + e.getMessage());
            }
        }, 10, DB_UPDATE, TimeUnit.SECONDS);
    }

    public void stop() {
        scheduler.shutdown();
    }

    /**
     * Aggiunge un listener per gli aggiornamenti della mappa
     * @param listener il listener da aggiungere
     */
    public static void addListener(MapUpdateListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * Rimuove un listener
     * @param listener il listener da rimuovere
     */
    public static void removeListener(MapUpdateListener listener) {
        listeners.remove(listener);
    }

    /**
     * Notifica tutti i listener che i dati sono stati aggiornati
     */
    private static void notifyListeners() {
        for (MapUpdateListener listener : listeners) {
            try {
                listener.onUpdate();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    /**
     * verifica la connessione
     * @throws SocketTimeoutException errore legato a timeout
     * @throws Exception errore generico dovuto da mancanza connessione/altro
     */
    private void checkConnection() {
        try {
            URL url = new URL("https://www.google.it/");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("HEAD");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            int responseCode = connection.getResponseCode();

            if (responseCode >= 200 && responseCode < 400) {
                if (!isOnline) {
                    isOnline = true;
                }
            } else {
                if (isOnline) {
                    isOnline = false;
                    notifyListeners();
                }
            }
            connection.disconnect();

        } catch (SocketTimeoutException e) {
            if (isOnline) {
                isOnline = false;
                notifyListeners();
            }
            System.err.println("Timeout di connessione o lettura: " + e.getMessage());
        } catch (Exception e) {
            if (isOnline) {
                isOnline = false;
                notifyListeners();
            }

        }
    }
    /**
     *
     * @return valore booleano indicante la connessione
     */
    public static boolean isOnline() {return isOnline;}
    /**
     *
     * @return ritorna il tempo dell'update
     */
    public static long getTimeUpdate() {return timeUpdate;}

}
