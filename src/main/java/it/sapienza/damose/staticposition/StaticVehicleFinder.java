package it.sapienza.damose.staticposition;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import it.sapienza.damose.model.Route;
import it.sapienza.damose.model.Stop;
import it.sapienza.damose.model.StopTime;
import it.sapienza.damose.model.Trip;
import it.sapienza.damose.model.offline.StaticVehicleInfo;

/**
 * Classe per individuare veicoli a seconda di parametri, con finestra temporale uniforme
 */
public class StaticVehicleFinder {

    private static final Map<String, Trip> tripsMap = GTFSStaticFetcher.getTripsMap();
    private static final Map<String, Route> routesMap = GTFSStaticFetcher.getRoutesMap();
    private static final Map<String, Stop> stopsMap = GTFSStaticFetcher.getStopsMap();
    private static Map<String, List<StopTime>> stopTimesByTripCache;

    private static final int START = 10;
    private static final int END = 5;
    /**
     *
     * @return uso cache per velocizzare la ricerca degli orari di fermata via trip
     */
    private static Map<String, List<StopTime>> getStopTimesByTrip() {
        if (stopTimesByTripCache == null) {
            stopTimesByTripCache = GTFSStaticFetcher.getStopTimes().stream()
                    .collect(Collectors.groupingBy(StopTime::getTripId));
        }
        return stopTimesByTripCache;
    }
    /**
     *
     * @return lista di tutti i veicoli
     */
    public static List<StaticVehicleInfo> getAll() {
        LocalTime now = LocalTime.now();
        return tripsMap.values().stream()
                .filter(t -> GTFSStaticFetcher.isServiceActive(t.getServiceId()))
                .map(t -> position(t, getStopTimesByTrip().get(t.getTripId()), now))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    /**
     *
     * @param routeName
     * @return lista veicoli in base al nome della linea
     */
    public static List<StaticVehicleInfo> getByRouteName(String routeName) {
    	if (routeName == null) {
			return new ArrayList<>();
		}
        String search = routeName.trim().toLowerCase();
        Set<String> routeIdSet = routesMap.values().stream()
                .filter(r -> r.getShortName() != null && r.getShortName().toLowerCase().equals(search) || r.getLongName() != null && r.getLongName().toLowerCase().equals(search))
                .map(Route::getRouteId)
                .collect(Collectors.toSet());

        if (routeIdSet.isEmpty()) {
			return Collections.emptyList();
		}

        LocalTime now = LocalTime.now();

        return tripsMap.values().stream()
                .filter(t -> routeIdSet.contains(t.getRouteId()) && GTFSStaticFetcher.isServiceActive(t.getServiceId()))
                .map(t -> position(t, getStopTimesByTrip().get(t.getTripId()), now))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    /**
     *
     * @param routeId
     * @return lista in base all'id della linea
     */
    public static List<StaticVehicleInfo> getByRouteId(String routeId) {
    	if (routeId == null) {
			return new ArrayList<>();
		}

        LocalTime now = LocalTime.now();
        return tripsMap.values().stream()
                .filter(t -> t.getRouteId().equals(routeId) && GTFSStaticFetcher.isServiceActive(t.getServiceId()))
                .map(t -> position(t, getStopTimesByTrip().get(t.getTripId()), now))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    /**
     *
     * @param stopName
     * @return lista veicoli in base al nome della fermata
     */
    public static List<StaticVehicleInfo> getByStopName(String stopName) {
    	if (stopName == null) {
			return new ArrayList<>();
		}

        String search = stopName.toLowerCase();
        Set<String> stopIdSet = stopsMap.values().stream()
                .filter(s -> s.getStopName().toLowerCase().contains(search))
                .map(Stop::getStopId)
                .collect(Collectors.toSet());

        if (stopIdSet.isEmpty()) {
			return Collections.emptyList();
		}

        LocalTime now = LocalTime.now();
        Map<String, List<StopTime>> tripTimes = getStopTimesByTrip();
        List<StaticVehicleInfo> results = new ArrayList<>();

        for (String stopId : stopIdSet) {
            List<StopTime> arrivals = StaticArriveTime.calculateArrive(stopId, now);
            for (StopTime arrival : arrivals) {
                Trip trip = tripsMap.get(arrival.getTripId());
                if (trip == null || !GTFSStaticFetcher.isServiceActive(trip.getServiceId())) {
					continue;
				}

                List<StopTime> times = tripTimes.get(trip.getTripId());
                StaticVehicleInfo current = position(trip, times, now);

                StopTime currentStopRef = (current != null && !current.getCurrentStopName().isEmpty())
                        ? findByStopName(times, current.getCurrentStopName())
                        : (times != null && !times.isEmpty() ? times.get(0) : null);

                if (currentStopRef != null) {
                    results.add(StaticVehicleFactory.build(trip, currentStopRef, arrival, arrival.getArrivalTime()));
                }
            }
        }

        results.sort(Comparator.comparing(StaticVehicleInfo::getArrivalTime));
        return results;
    }
    /**
     *
     * @param stopId
     * @return lista veicoli in base all'id della fermata
     */
    public static List<StaticVehicleInfo> getByStopId(String stopId) {
    	if (stopId == null) {
			return new ArrayList<>();
		}

        LocalTime now = LocalTime.now();
        Map<String, List<StopTime>> tripTimes = getStopTimesByTrip();
        List<StopTime> arrivals = StaticArriveTime.calculateArrive(stopId, now);
        List<StaticVehicleInfo> results = new ArrayList<>();

        for (StopTime arrival : arrivals) {
            Trip trip = tripsMap.get(arrival.getTripId());
            if (trip == null || !GTFSStaticFetcher.isServiceActive(trip.getServiceId())) {
				continue;
			}

            List<StopTime> times = tripTimes.get(trip.getTripId());
            StaticVehicleInfo current = position(trip, times, now);

            StopTime currentStopRef = (current != null && !current.getCurrentStopName().isEmpty())
                    ? findByStopName(times, current.getCurrentStopName())
                    : (times != null && !times.isEmpty() ? times.get(0) : null);

            if (currentStopRef != null) {
                results.add(StaticVehicleFactory.build(trip, currentStopRef, arrival, arrival.getArrivalTime()));
            }
        }

        results.sort(Comparator.comparing(StaticVehicleInfo::getArrivalTime));
        return results;
    }
    /**
     *
     * @param trip
     * @param times
     * @param now
     * @return il veicolo secondo dati statici e la sua posizione
     */
    private static StaticVehicleInfo position(Trip trip, List<StopTime> times, LocalTime now) {
        if (times == null || times.isEmpty() || trip == null) {
			return null;
		}

        LocalTime start = now.minusMinutes(START), end = now.plusMinutes(END);

        times.sort(Comparator.comparing(StopTime::getArrivalTime));

        StopTime lastPassed = null, nextUpcoming = null;

        for (StopTime st : times) {
            LocalTime at = st.getArrivalTime();
            if (at == null || at.isBefore(start) || at.isAfter(end)) {
				continue;
			}

            if (at.isAfter(now)) {
            nextUpcoming = st;
            break;
            }
            lastPassed = st;
        }

        if (lastPassed == null || nextUpcoming == null || now.isBefore(lastPassed.getArrivalTime()) || now.isAfter(nextUpcoming.getArrivalTime())) {
			return null;
		}

        return StaticVehicleFactory.build(trip, lastPassed, nextUpcoming, nextUpcoming.getArrivalTime());
    }


    /**
     *
     * @param vehicles
     * @param minLat
     * @param minLon
     * @param maxLat
     * @param maxLon
     * @return lista per filtro area
     */
    public static List<StaticVehicleInfo> getByArea(List<StaticVehicleInfo> vehicles, double minLat, double minLon, double maxLat, double maxLon) {
        return vehicles.stream()
                .filter(v -> v.getPosition() != null)
                .filter(v -> {
                    double lat = v.getPosition().getLatitude();
                    double lon = v.getPosition().getLongitude();
                    return lat >= minLat && lat <= maxLat && lon >= minLon && lon <= maxLon;
                })
                .collect(Collectors.toList());
    }



    /**
     * 	Metodo che trova gli orari dal nome della fermata
     *
     * @param stopTimes
     * @param stopName
     * @return trova orari di fermata dal nome
     */
    public static StopTime findByStopName(List<StopTime> stopTimes, String stopName) {
        if (stopTimes == null || stopName == null) {
			return null;
		}

        return stopTimes.stream()
            .filter(st -> {
                Stop stop = stopsMap.get(st.getStopId());
                return stop != null && stop.getStopName().equals(stopName);
            })
            .findFirst()
            .orElse(null);
    }

}


