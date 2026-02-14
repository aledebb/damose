package it.sapienza.damose.mapview;

import java.util.ArrayList;
import java.util.List;

import javax.swing.SwingUtilities;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.GeoPosition;

import it.sapienza.damose.mapview.waypoint.MapManager;
import it.sapienza.damose.mapview.waypoint.Search;
import it.sapienza.damose.model.Stop;
import it.sapienza.damose.model.offline.StaticVehicleInfo;
import it.sapienza.damose.model.realtime.VehicleInfo;
import it.sapienza.damose.realtimefetch.RealTimeScheduler;
import it.sapienza.damose.realtimeposition.VehicleFinder;
import it.sapienza.damose.staticposition.GTFSStaticFetcher;
import it.sapienza.damose.staticposition.StaticVehicleFinder;

/**
 * Gestisce i filtri di ricerca sulla mappa e l'aggiornamento automatico dei dati.
 * Supporta sia la modalità real-time che quella offline con ovviamente cambio delle funzionalità
 * Riceverà aggiornamenti ogni 30 secondi se real time ed essi saranno validi e disegnati su mappa fino alla scadenza di essi
 */
public class MapFilter implements MapUpdateListener {

    private final JXMapViewer mapViewer;
    private FilterType currentF;
    private String currentS;
    private Double areaMinLat;
    private Double areaMinLon;
    private Double areaMaxLat;
    private Double areaMaxLon;
    private int zoom;

    public enum FilterType {
        ROUTE_ID,
        ROUTE_NAME,
        STOP_ID,
        STOP_NAME,
        NOTHING
    }

    public MapFilter(JXMapViewer mapViewer) {
        this.mapViewer = mapViewer;
        this.currentF = FilterType.NOTHING;
        this.currentS = null;
        RealTimeScheduler.addListener(this);
    }

    /**
     * Applica un filtro sulla mappa
     * @param filterType tipo di filtro da applicare
     * @param searchValue valore da cercare
     */
    public void applyFilter(FilterType filterType, String searchValue) {
        this.currentF = filterType;
        this.currentS = searchValue;
        this.areaMinLat = null;
        this.areaMinLon = null;
        this.areaMaxLat = null;
        clearMap();
        updateMap();
    }

    /**
     * Applica un filtro sulla mappa con filtro per area geografica
     * @param filterType tipo di filtro da applicare
     * @param searchValue valore da cercare
     * @param minLat latitudine minima dell'area
     * @param minLon longitudine minima dell'area
     * @param maxLat latitudine massima dell'area
     * @param maxLon longitudine massima dell'area
     */
    public void applyArea(FilterType filterType, String searchValue,  double minLat, double minLon, double maxLat, double maxLon) {
        this.currentF = filterType;
        this.currentS = searchValue;
        this.areaMinLat = minLat;
        this.areaMinLon = minLon;
        this.areaMaxLat = maxLat;
        this.areaMaxLon = maxLon;
        clearMap();
        updateMap();
    }

    /**
     * Rimuove tutti i filtri
     */
    public void clearFilter() {
        this.currentF = FilterType.NOTHING;
        this.currentS = null;
        this.areaMinLat = null;
        this.areaMinLon = null;
        this.areaMaxLat = null;
        this.areaMaxLon = null;
        clearMap();
    }
    /**
     * cosa fare quando riceve un aggiornamento da RealTimeScheduler
     */
    @Override
    public void onUpdate() {
        SwingUtilities.invokeLater(this::updateMap);
    }
    /**
     * aggiorna la mappa a seconda dei filtri selezionati
     */
    private void updateMap() {
        if (currentF == FilterType.NOTHING || currentS == null) {
			return;
		}

        clearMap();
        switch (currentF) {
            case ROUTE_ID:
                updateByRouteId(currentS);
                break;
            case ROUTE_NAME:
                updateByRouteName(currentS);
                break;
            case STOP_ID:
                updateByStopId(currentS);
                break;
            case STOP_NAME:
                updateByStopName(currentS);
                break;
            default:
                break;
        }
        mapViewer.setZoom(zoom);
        mapViewer.repaint();

    }
    /**
     *
     * @return valore booleano indicante se ha filtro per area
     */
    private boolean hasAreaFilter() {
        return areaMinLat != null && areaMinLon != null && areaMaxLat != null && areaMaxLon != null;
    }
	/**
	 * visualizza in base all'id della linea
	 * @param routeId
	 */
    private void updateByRouteId(String routeId) {
        if (RealTimeScheduler.isOnline()) {
            List<VehicleInfo> vehicles = VehicleFinder.getByRouteId(routeId);
            if (hasAreaFilter()) {
				vehicles = VehicleFinder.getByArea(vehicles, areaMinLat, areaMinLon, areaMaxLat, areaMaxLon);
			}

            if (!vehicles.isEmpty()) {
            	MapManager.addOnlineVehicles(vehicles, mapViewer);
                MapManager.waypointsOnline(vehicles, mapViewer);
                return;
            }
        }

        List<StaticVehicleInfo> vehiclesOff = StaticVehicleFinder.getByRouteId(routeId);
        if (hasAreaFilter()) {
			vehiclesOff = StaticVehicleFinder.getByArea(vehiclesOff, areaMinLat, areaMinLon, areaMaxLat, areaMaxLon);
		}

        if (!vehiclesOff.isEmpty()) {
        	MapManager.addOfflineVehicles(vehiclesOff, mapViewer);
            MapManager.waypointStatic(vehiclesOff, mapViewer);
        }


    }
    /**
     * visualizza in base al nome della linea
     * @param routeName
     */
    private void updateByRouteName(String routeName) {
        if (RealTimeScheduler.isOnline()) {
            List<VehicleInfo> vehicles = VehicleFinder.getByRouteName(routeName);
            if (hasAreaFilter()) {
				vehicles = VehicleFinder.getByArea(vehicles, areaMinLat, areaMinLon, areaMaxLat, areaMaxLon);
			}

            if (!vehicles.isEmpty()) {
            	MapManager.addOnlineVehicles(vehicles, mapViewer);
                MapManager.waypointsOnline(vehicles, mapViewer);
                return;
            }
        }

        List<StaticVehicleInfo> vehiclesOff = StaticVehicleFinder.getByRouteName(routeName);
        if (hasAreaFilter()) {
			vehiclesOff = StaticVehicleFinder.getByArea(vehiclesOff, areaMinLat, areaMinLon, areaMaxLat, areaMaxLon);
		}

        if (!vehiclesOff.isEmpty()) {
        	MapManager.addOfflineVehicles(vehiclesOff, mapViewer);
        	MapManager.waypointStatic(vehiclesOff, mapViewer);
        }
    }
    /**
     * visualizza in base all'id della fermata
     * @param stopId
     */
    private void updateByStopId(String stopId) {
        Stop stop = GTFSStaticFetcher.getStopsMap().get(stopId);
        if (stop == null) {
			return;
		}

        List<Stop> stops = new ArrayList<>();
        stops.add(stop);

        if (RealTimeScheduler.isOnline()) {
            List<VehicleInfo> vehicles = VehicleFinder.getByStopId(stopId);
            if (hasAreaFilter()) {
				vehicles = VehicleFinder.getByArea(vehicles, areaMinLat, areaMinLon, areaMaxLat, areaMaxLon);
			}

            MapManager.addOnlineVehicles(vehicles, mapViewer);
            MapManager.addChosedWaypoints(stops, mapViewer, true);
        } else {
            List<StaticVehicleInfo> vehiclesOff = StaticVehicleFinder.getByStopId(stopId);
            if (hasAreaFilter()) {
				vehiclesOff = StaticVehicleFinder.getByArea(vehiclesOff, areaMinLat, areaMinLon, areaMaxLat, areaMaxLon);
			}

            MapManager.addOfflineVehicles(vehiclesOff, mapViewer);
            MapManager.addChosedWaypoints(stops, mapViewer, false);
        }
        centerOnStop(stop.getLat(), stop.getLon());
    }
    /**
     * visualizza in base al nome della fermata
     * @param stopName
     */
    private void updateByStopName(String stopName) {
        List<Stop> stops = Search.searchStopsByName(stopName);
        if (stops.isEmpty()) {
			return;
		}

        if (RealTimeScheduler.isOnline()) {
            List<VehicleInfo> vehicles = VehicleFinder.getByStopName(stopName);
            if (hasAreaFilter()) {
				vehicles = VehicleFinder.getByArea(vehicles, areaMinLat, areaMinLon, areaMaxLat, areaMaxLon);
			}

            MapManager.addOnlineVehicles(vehicles, mapViewer);
            MapManager.addChosedWaypoints(stops, mapViewer, true);
        } else {
            List<StaticVehicleInfo> vehiclesOff = StaticVehicleFinder.getByStopName(stopName);
            if (hasAreaFilter()) {
				vehiclesOff = StaticVehicleFinder.getByArea(vehiclesOff, areaMinLat, areaMinLon, areaMaxLat, areaMaxLon);
			}

            MapManager.addOfflineVehicles(vehiclesOff, mapViewer);
            MapManager.addChosedWaypoints(stops, mapViewer, false);
        }
        centerOnStop(stops.get(0).getLat(), stops.get(0).getLon());
    }

    /**
     * Centra sulla fermata
     * @param lat
     * @param lon
     */
    private void centerOnStop(double lat, double lon) {
    	zoom = 16;
        mapViewer.setZoom(zoom);
        mapViewer.setAddressLocation(new GeoPosition(lat, lon));
    }

    /**
     * pulisci waypoints
     */
    public void clearMap() {
        mapViewer.removeAll();
        mapViewer.repaint();
    }
    /**
     * rimuovi listener
     */
    public void cleanup() {RealTimeScheduler.removeListener(this);}
    /**
     *
     * @return filtro attuale
     */
    public FilterType getCurrentFilterType() {return currentF; }
    /**
     *
     * @return ritorna valore ricercato
     */
    public String getCurrentSearchValue() { return currentS; }
    /**
     *
     * @return se filtrazione attiva
     */
    public boolean isFilterActive() { return currentF != FilterType.NOTHING && currentS != null; }
}