package it.sapienza.damose.staticfetch;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import it.sapienza.damose.model.StopTime;
import it.sapienza.damose.model.Trip;
import it.sapienza.damose.model.realtime.TripDelay;
import it.sapienza.damose.realtimefetch.RealTimeData;
import it.sapienza.damose.realtimefetch.TripStatusCodes;
import it.sapienza.damose.realtimeposition.Prediction;
import it.sapienza.damose.staticposition.GTFSStaticFetcher;

/**
 * Classe contenente metodi utili per gestire gli arrivi ad una fermata.
 * 3 tipi:
 * Offline (tramite principalmente classe StopTimes)
 * Online: (getDelay())
 * Prediction: (realtime + ritardo medio di quel giorno e quell'ora)
 */
public class ArrivalInfo {

    private static Map<String, List<StopTime>> stopTimesMap;

    private String tripId;
    private String routeId;
    private LocalTime arrivalTime;
    private LocalTime predicted;
    /**
     *
     * @param tripId
     * @param routeId
     * @param arrivalTime
     */
    public ArrivalInfo(String tripId, String routeId, LocalTime arrivalTime) {
    	this.tripId = tripId;
    	this.routeId = routeId;
    	this.arrivalTime = arrivalTime; }
    /**
     *
     * @param tripId
     * @param routeId
     * @param arrivalTime
     * @param predicted
     */
    public ArrivalInfo(String tripId, String routeId, LocalTime arrivalTime, LocalTime predicted) {
    	this.tripId = tripId;
    	this.routeId = routeId;
    	this.arrivalTime = arrivalTime;
    	this.predicted = predicted;
    	}

    /**
     * @return identificativo del viaggio
     */
    public String getTripId() { return tripId; }

    /**
     * @return identificativo della linea
     */
    public String getRouteId() { return routeId; }

    /**
     * @return orario di arrivo
     */
    public LocalTime getArrivalTime() { return arrivalTime; }

    /**
     * @return orario previsto dal sistema di predizione
     */
    public LocalTime getPrediction() { return predicted; }

    /**
     * Comparator per l'ordinamento degli arrivi
     */
    private static Comparator<ArrivalInfo> arrivalComparator() {
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        return Comparator.comparing(a -> {
            LocalTime t = a.getArrivalTime();
            LocalDateTime arrivalDateTime = LocalDateTime.of(today, t);
            if (arrivalDateTime.isBefore(now) || arrivalDateTime.equals(now)) {
                arrivalDateTime = arrivalDateTime.plusDays(1);
            }
            return arrivalDateTime;
        });
    }

    /**
     * @param stopId identificativo della fermata
     * @return lista degli arrivi basati su dati realtime
     */
    public static List<ArrivalInfo> getOnlineArrivals(String stopId) {
        LocalDateTime now = LocalDateTime.now();
        List<ArrivalInfo> arrivals = new ArrayList<>();

        for (TripDelay td : RealTimeData.getDelays()) {
            if (!stopId.equals(td.getStopId()) || td.getTripStatus() == TripStatusCodes.CANCELED || td.getStopStatus() == TripStatusCodes.SKIPPED) {
				continue;
			}

            long tdTime = td.getTime();
            if (tdTime <= 0) {
				continue;
			}

            LocalDateTime arrival = LocalDateTime.ofEpochSecond(
                    tdTime, 0,
                    ZoneId.systemDefault().getRules().getOffset(now)
            );

            arrivals.add(new ArrivalInfo(td.getTripId(), td.getRouteId(), arrival.toLocalTime()));
        }

        arrivals.sort(arrivalComparator());
        return arrivals.stream().limit(4).collect(Collectors.toList());
    }

    /**
     * @param stopId identificativo della fermata
     * @return lista degli arrivi basati su predizione
     */
    public static List<ArrivalInfo> getPredictedArrivals(String stopId) {
        LocalDateTime now = LocalDateTime.now();
        Prediction predict = new Prediction();
        List<ArrivalInfo> arrivals = new ArrayList<>();

        for (TripDelay td : RealTimeData.getDelays()) {
            if (!stopId.equals(td.getStopId()) || td.getTripStatus() == TripStatusCodes.CANCELED || td.getStopStatus() == TripStatusCodes.SKIPPED) {
				continue;
			}

            long tdTime = td.getTime();
            if (tdTime <= 0) {
				continue;
			}

            long stopTime = tdTime - td.getDelay();

            LocalTime scheduledTime = LocalDateTime.ofEpochSecond(stopTime, 0,ZoneId.systemDefault().getRules().getOffset(now)
            ).toLocalTime();

            LocalTime arrivalTime = LocalDateTime.ofEpochSecond(
                    tdTime, 0,
                    ZoneId.systemDefault().getRules().getOffset(now)
            ).toLocalTime();

            LocalTime predictedTime = predict.getPrediction(scheduledTime, td.getRouteId(), td);
            arrivals.add(new ArrivalInfo(td.getTripId(), td.getRouteId(), arrivalTime, predictedTime));
        }

        arrivals.sort(arrivalComparator());
        return arrivals.stream().limit(4).collect(Collectors.toList());
    }

    /**
     * @param stopId identificativo della fermata
     * @return lista degli arrivi basati su dati statici
     */
    public static List<ArrivalInfo> getOfflineArrivals(String stopId) {
        Map<String, Trip> tripMap = GTFSStaticFetcher.getTripsMap();

        if (stopTimesMap == null) {
			stopTimesMap = GTFSStaticFetcher.getStopTimes().stream().collect(Collectors.groupingBy(StopTime::getStopId));
		}
        List<ArrivalInfo> arrivals = new ArrayList<>();
        List<StopTime> stopTimes = stopTimesMap.getOrDefault(stopId, Collections.emptyList());
        LocalTime now = LocalTime.now();

        for (StopTime st : stopTimes) {
            if ((st.getArrivalTime() == null) || st.getArrivalTime().isBefore(now)) {
				continue;
			}

            Trip trip = tripMap.get(st.getTripId());
            if ((trip == null) || !GTFSStaticFetcher.isServiceActive(trip.getServiceId())) {
				continue;
			}

            arrivals.add(new ArrivalInfo(st.getTripId(), trip.getRouteId(), st.getArrivalTime()));
        }

        arrivals.sort(arrivalComparator());
        return arrivals.stream().limit(4).collect(Collectors.toList());
    }
}