package it.sapienza.damose.mapview.waypoint;

import java.util.List;
import java.util.stream.Collectors;

import it.sapienza.damose.model.Route;
import it.sapienza.damose.model.Stop;
import it.sapienza.damose.staticposition.GTFSStaticFetcher;
/**
 * Classe di ricerca in base a nomi/id. Restituisce liste in caso di più risultati
 */
public class Search {
	/**
	 *
	 * @param name
	 * @return lista fermate in base al nome
	 */
    public static List<Stop> searchStopsByName(String name) {
        return GTFSStaticFetcher.getStopsMap().values().stream()
        		.filter(s -> s.getStopName() != null && s.getStopName().toLowerCase().contains(name.toLowerCase()))
        		.collect(Collectors.toList());
    }
    /**
     *
     * @param id
     * @return lista fermate in base all'id
     */
    public static List<Stop> searchStopsById(String id) {
        return GTFSStaticFetcher.getStopsMap().values().stream()
        		.filter(s -> s.getStopId() != null && s.getStopId().contains(id))
        		.collect(Collectors.toList());
    }
    /**
     *
     * @param name
     * @return lista linee in base al nome
     */
    public static List<Route> searchRoutesByName(String name) {
        return GTFSStaticFetcher.getRoutesMap().values().stream()
            .filter(r -> {
                boolean shortName = r.getShortName() != null && r.getShortName().equalsIgnoreCase(name.trim());
                boolean longName = r.getLongName() != null && r.getLongName().toLowerCase().contains(name.trim().toLowerCase());
                return shortName || longName;})
            .collect(Collectors.toList());
    }
    /**
     *
     * @param id
     * @return lista linee in base all'id
     */
    public static List<Route> searchRoutesById(String id) {
        return GTFSStaticFetcher.getRoutesMap().values().stream()
            .filter(r -> r.getRouteId() != null && r.getRouteId().toLowerCase().contains(id.toLowerCase()))
            .collect(Collectors.toList());
    }
}
