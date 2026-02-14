package it.sapienza.damose.ui;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import it.sapienza.damose.database.preferences.ConfigFavourites;
import it.sapienza.damose.database.profile.User;
import it.sapienza.damose.model.Stop;
import it.sapienza.damose.staticposition.GTFSStaticFetcher;

/**
 * Classe statica per gestire le fermate preferite con integrazione database
 */
public class favoritesManager {

    // Set di ID fermata preferite
    private static final Set<String> favorites = new LinkedHashSet<>();

    // Lista di listener da notificare quando cambiano i preferiti
    private static final List<FavoritesChangeListener> listeners = new ArrayList<>();

    // Utente corrente (null se guest)
    private static User currentUser = null;

    // Istanza di ConfigFavourites per accesso al database
    private static final ConfigFavourites configFavourites = new ConfigFavourites();

    /**
     * Imposta l'utente corrente e carica i suoi preferiti dal database
     */
    public static void setCurrentUser(User user) {
        currentUser = user;
        loadFavoritesFromDatabase();
    }

    /**
     * Carica i preferiti dell'utente corrente dal database
     */
    private static void loadFavoritesFromDatabase() {
        if (currentUser == null) {
            favorites.clear();
            return;
        }

        try {
            List<String> stopIds = configFavourites.getStops(currentUser);
            favorites.clear();
            favorites.addAll(stopIds);
            notifyListeners();
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Errore nel caricamento dei preferiti dal database");
        }
    }

    /**
     * Aggiunge una fermata ai preferiti
     */
    public static void add(String id, String name) {
        if (favorites.add(id)) {
            // Salva nel database se c'è un utente loggato
            if (currentUser != null) {
                try {
                    configFavourites.addStop(currentUser, id);
                } catch (SQLException e) {
                    e.printStackTrace();
                    System.err.println("Errore nel salvataggio del preferito nel database");
                    favorites.remove(id); // Rollback
                    return;
                }
            }
            notifyListeners();
        }
    }

    /**
     * Rimuove una fermata dai preferiti
     */
    public static void remove(String id) {
        if (favorites.remove(id)) {
            // Rimuovi dal database se c'è un utente loggato
            if (currentUser != null) {
                try {
                    configFavourites.removeStop(currentUser, id);
                } catch (SQLException e) {
                    e.printStackTrace();
                    System.err.println("Errore nella rimozione del preferito dal database");
                    favorites.add(id); // Rollback
                    return;
                }
            }
            notifyListeners();
        }
    }

    /**
     * Verifica se una fermata è nei preferiti
     */
    public static boolean isFavorite(String id) {
        return favorites.contains(id);
    }

    /**
     * Restituisce il set di tutti gli ID preferiti
     */
    public static Set<String> getAll() {
        return new LinkedHashSet<>(favorites);
    }

    /**
     * Restituisce la lista di oggetti Stop completi per tutte le fermate preferite
     */
    public static List<Stop> getFavoriteStops() {
        List<Stop> stops = new ArrayList<>();
        Map<String, Stop> stopsMap = GTFSStaticFetcher.getStopsMap();

        for (String stopId : favorites) {
            Stop stop = stopsMap.get(stopId);
            if (stop != null) {
                stops.add(stop);
            }
        }

        return stops;
    }

    /**
     * Aggiungi un listener per essere notificato dei cambiamenti
     */
    public static void addListener(FavoritesChangeListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * Rimuovi un listener
     */
    public static void removeListener(FavoritesChangeListener listener) {
        listeners.remove(listener);
    }

    /**
     * Notifica tutti i listener che i preferiti sono cambiati
     */
    private static void notifyListeners() {
        List<Stop> favoriteStops = getFavoriteStops();
        for (FavoritesChangeListener listener : listeners) {
            listener.onFavoritesChanged(favoriteStops);
        }
    }

    /**
     * Pulisce i preferiti (usato quando l'utente fa logout)
     */
    public static void clearFavorites() {
        favorites.clear();
        currentUser = null;
        notifyListeners();
    }

    /**
     * Interfaccia per ascoltare i cambiamenti nei preferiti
     */
    public interface FavoritesChangeListener {
        void onFavoritesChanged(List<Stop> favorites);
    }
}
