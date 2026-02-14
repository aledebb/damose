package it.sapienza.damose.staticposition;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import it.sapienza.damose.model.Calendar;
import it.sapienza.damose.model.Route;
import it.sapienza.damose.model.Stop;
import it.sapienza.damose.model.StopTime;
import it.sapienza.damose.model.Trip;
import it.sapienza.damose.staticfetch.CsvReader;
import it.sapienza.damose.staticfetch.TimeFormatter;

/**
 * Classe per fetch dei dati statici
 */
public final class GTFSStaticFetcher {

    private static final List<Stop> stops = new ArrayList<>();
    private static final List<Route> routes = new ArrayList<>();
    private static final List<Trip> trips = new ArrayList<>();
    private static final List<StopTime> stopTimes = new ArrayList<>();
    private static final List<Calendar> calendars = new ArrayList<>();
    private static final Set<String> activeServices = new HashSet<>();
    private static final Map<Integer, List<StopTime>> stopTimesByHour = new HashMap<>();
    private static Map<String, Stop> stopsMap;
    private static Map<String, Route> routesMap;
    private static Map<String, Trip> tripsMap;
    private static Map<String, List<Calendar>> calendarsMap;

    /**
     * carica tutte le liste a partire dai file txt e crea le mappe, utili per ricerche più veloci
     */
    public static void init() {
        try {
            ClassLoader cl = GTFSStaticFetcher.class.getClassLoader();
            parseStops(cl.getResourceAsStream("gtfs/stops.txt"));
            parseRoutes(cl.getResourceAsStream("gtfs/routes.txt"));
            parseTrips(cl.getResourceAsStream("gtfs/trips.txt"));
            parseStopTimes(cl.getResourceAsStream("gtfs/stop_times.txt"));
            parseCalendar(cl.getResourceAsStream("gtfs/calendar_dates.txt"));
            stopsMap = stops.stream().collect(Collectors.toMap(Stop::getStopId, a -> a, (a, b) -> a));
            routesMap = routes.stream().collect(Collectors.toMap(Route::getRouteId, a -> a, (a, b) -> a));
            tripsMap = trips.stream().collect(Collectors.toMap(Trip::getTripId, a -> a, (a, b) -> a));
            calendarsMap = calendars.stream().collect(Collectors.groupingBy(Calendar::getServiceId));
            activeServices();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @param serviceId
     * @return true se attivo, false altrimenti
     */
    public static boolean isServiceActive(String serviceId) {
        return activeServices.contains(serviceId);
    }

    /**
     * @return ritorna map degli orari in base all'ora
     */
    public static Map<Integer, List<StopTime>> getStopTimesByHour() {
        return stopTimesByHour;
    }

    public static List<Stop> getStops() { return stops; }
    public static List<Route> getRoutes() { return routes; }
    public static List<Trip> getTrips() { return trips; }
    public static List<StopTime> getStopTimes() { return stopTimes; }
    public static List<Calendar> getCalendars() { return calendars; }

    /**
     * @return map delle fermate
     */
    public static Map<String, Stop> getStopsMap() {
        return stopsMap;
    }

    /**
     * @return map delle linee
     */
    public static Map<String, Route> getRoutesMap() {
        return routesMap;
    }

    /**
     * @return map dei trips
     */
    public static Map<String, Trip> getTripsMap() {
        return tripsMap;
    }

    /**
     * @return map dei calendari
     */
    public static Map<String, List<Calendar>> getCalendarsMap() {
        return calendarsMap;
    }
    /**
     * Parsing degl
     * @param is
     * @throws Exception
     */
    private static void parseStops(InputStream is) throws Exception {
        if (is == null) {
			return;
		}
        Function<String, String> sanitize = s -> s == null ? "" : s.replace("\"", "").trim();
        for (String[] r : CsvReader.read(is)) {
            if (r.length >= 4) {
                try {
                    String id = r[0];
                    String name = sanitize.apply(r[2]);
                    double lat = r.length > 4 && !r[4].isEmpty() ? Double.parseDouble(r[4]) : 0.0;
                    double lon = r.length > 5 && !r[5].isEmpty() ? Double.parseDouble(r[5]) : 0.0;
                    stops.add(new Stop(id, name, lat, lon));
                } catch (NumberFormatException ignored) {}
            }
        }
    }

    private static void parseRoutes(InputStream is) throws Exception {
        if (is == null) {
			return;
		}
        for (String[] r : CsvReader.read(is)) {
            if (r.length >= 5) {
                try {
                    Integer temp = r[4].isEmpty() ? 3 : Integer.parseInt(r[4]);
                    routes.add(new Route(r[0], r[2], r[3], temp.shortValue()));
                } catch (Exception ignored) {}
            }
        }
    }

    private static void parseTrips(InputStream is) throws Exception {
        if (is == null) {
			return;
		}
        for (String[] r : CsvReader.read(is)) {
            if (r.length >= 6) {
                try {
                    int direction = r[5].isEmpty() ? 0 : Integer.parseInt(r[5]);
                    String shapeId = r.length > 6 ? r[6] : "";
                    trips.add(new Trip(r[2], r[0], r[1], r[3], direction, shapeId));
                } catch (Exception ignored) {}
            }
        }
    }

    private static void parseStopTimes(InputStream is) throws Exception {
        if (is == null) {
			return;
		}
        for (String[] r : CsvReader.read(is)) {
            if (r.length >= 5) {
                try {
                    StopTime st = new StopTime(
                            r[0],
                            TimeFormatter.parseTime(r[1]),
                            TimeFormatter.parseTime(r[2]),
                            r[3],
                            Integer.parseInt(r[4])
                    );
                    stopTimes.add(st);
                    if (st.getArrivalTime() != null) {
                        stopTimesByHour
                                .computeIfAbsent(st.getArrivalTime().getHour(), k -> new ArrayList<>())
                                .add(st);
                    }
                } catch (Exception ignored) {}
            }
        }
    }

    private static void parseCalendar(InputStream is) throws Exception {
        if (is == null) {
			return;
		}
        for (String[] r : CsvReader.read(is)) {
            if (r.length >= 2) {
                String serviceId = r[0];
                LocalDate date = LocalDate.parse(r[1], DateTimeFormatter.BASIC_ISO_DATE);
                int exceptionType = r.length >= 3 && !r[2].trim().isEmpty()
                        ? Integer.parseInt(r[2].trim())
                        : 1;
                calendars.add(new Calendar(serviceId, date, exceptionType));
            }
        }
    }

    /**
     * metodo per restituire le fermate in base di tale linea
     * @param routeId
     * @return lista stops in base alla linea
     */
    public static List<Stop> getStopsByRoute(String routeId) {
        Set<String> tripIds = trips.stream()
                .filter(t -> t.getRouteId().equals(routeId))
                .map(Trip::getTripId)
                .collect(Collectors.toSet());

        Set<String> stopIds = stopTimes.stream()
                .filter(st -> tripIds.contains(st.getTripId()))
                .map(StopTime::getStopId)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        return stops.stream()
                .filter(s -> stopIds.contains(s.getStopId()))
                .collect(Collectors.toList());
    }

    /**
     * metodo per ottenere il nome della linea in base al tripid
     * @param tripId
     * @return shortName della linea
     */
    public static String getRouteName(String tripId) {
        Trip trip = tripsMap.get(tripId);
        if (trip == null) {
			return "";
		}
        Route route = routesMap.get(trip.getRouteId());
        return route != null ? route.getShortName() : "";
    }

    /**
     * @return id dal nome della fermata
     */
    public static String findStopIdByName(String name) {
        for (Stop stop : GTFSStaticFetcher.getStops()) {
            if (stop.getStopName().equalsIgnoreCase(name)) {
                return stop.getStopId();
            }
        }
        return null;
    }

    /**
     * @return id dal nome della linea
     */
    public static String findRouteIdByName(String shortName) {
        for (Route route : GTFSStaticFetcher.getRoutes()) {
            if (route.getShortName().equalsIgnoreCase(shortName)) {
                return route.getRouteId();
            }
        }
        return null;
    }

    /**
     * @return nome della fermata dall'id
     */
    public static String findStopNameById(String stopId) {
        for (Stop stop : GTFSStaticFetcher.getStops()) {
            if (stop.getStopId().equals(stopId)) {
                return stop.getStopName();
            }
        }
        return null;
    }


    /**
     * aggiunge i servizi attivi in quel giorno
     */
    private static void activeServices() {
        LocalDate t = LocalDate.now();

        Set<String> include = calendars.stream()
                .filter(c -> c.getDate().equals(t) && c.getException() == 1)
                .map(Calendar::getServiceId)
                .collect(Collectors.toSet());

        Set<String> exclude = calendars.stream()
                .filter(c -> c.getDate().equals(t) && c.getException() == 2)
                .map(Calendar::getServiceId)
                .collect(Collectors.toSet());

        if (!include.isEmpty()) {
			activeServices.addAll(include);
		} else {
			calendars.forEach(c -> activeServices.add(c.getServiceId()));
		}

        activeServices.removeAll(exclude);
    }
}
