package it.sapienza.damose.realtimeposition;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import it.sapienza.damose.model.Route;
import it.sapienza.damose.model.realtime.VehicleInfo;
import it.sapienza.damose.realtimefetch.RealTimeData;
import it.sapienza.damose.staticposition.GTFSStaticFetcher;
/**
 * Classe di ricerca per veicolo real time
 */
public class VehicleFinder {
	/**
	 *
	 * @return lista di tutti i veicoli attivi
	 */
    public static List<VehicleInfo> getAll() {
        return RealTimeData.getVehicles();
    }
    /**
     *
     * @param routeId
     * @return lista di tutti i veicoli per id linea
     */
    public static List<VehicleInfo> getByRouteId(String routeId) {
        if (routeId == null) {
			return new ArrayList<>();
		}

        return RealTimeData.getVehicles().stream()
                .filter(v -> routeId.equals(v.getRouteId()))
                .collect(Collectors.toList());
    }
    /**
     *
     * @param routeName
     * @return lista per nome linea
     */
    public static List<VehicleInfo> getByRouteName(String routeName) {
        if (routeName == null) {
			return new ArrayList<>();
		}

        return RealTimeData.getVehicles().stream()
                .filter(v -> {
                    String routeId = v.getRouteId();
                    if (routeId == null) {
						return false;
					}
                    Route route = GTFSStaticFetcher.getRoutesMap().get(routeId);
                    return route != null && (routeName.equalsIgnoreCase(route.getShortName()) || routeName.equalsIgnoreCase(route.getLongName()));})
                .collect(Collectors.toList());
    }
    /**
     *
     * @param stopId
     * @return lista veicoli per id fermata
     */
    public static List<VehicleInfo> getByStopId(String stopId) {
        if (stopId == null) {
			return new ArrayList<>();
		}

        return RealTimeData.getVehicles().parallelStream()
                .filter(v -> v.getTripId() != null)
                .filter(v -> RealTimeData.getDelays().stream()
                               .anyMatch(d ->v.getTripId().equals(d.getTripId()) &&stopId.equals(d.getStopId()))
                )
                .collect(Collectors.toList());
    }
    /**
     * @return Lista veicoli per nome fermata
     */
    public static List<VehicleInfo> getByStopName(String stopName) {
        if (stopName == null) {
			return new ArrayList<>();
		}

        Set<String> match = GTFSStaticFetcher.getStopsMap().entrySet().stream()
                .filter(e -> e.getValue().getStopName().toLowerCase().contains(stopName.toLowerCase()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        if (match.isEmpty()) {
			return new ArrayList<>();
		}

        return RealTimeData.getVehicles().parallelStream()
                .filter(v -> v.getTripId() != null)
                .filter(v -> RealTimeData.getDelays().stream()
                          .anyMatch(d ->v.getTripId().equals(d.getTripId()) && match.contains(d.getStopId())))
                .collect(Collectors.toList());
    }


    /**
     *
     * @param vehicles
     * @param minLat
     * @param minLon
     * @param maxLat
     * @param maxLon
     * @return Lista veicoli per filtro area
     */
    public static List<VehicleInfo> getByArea(List<VehicleInfo> vehicles, double minLat, double minLon,double maxLat, double maxLon) {
        return vehicles.stream()
                .filter(v ->v.getLat() >= minLat && v.getLat() <= maxLat && v.getLon() >= minLon && v.getLon() <= maxLon)
                .collect(Collectors.toList());
    }


}
