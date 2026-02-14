package it.sapienza.damose.mapview.waypoint;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.WaypointPainter;

import it.sapienza.damose.model.Stop;
import it.sapienza.damose.model.offline.StaticVehicleInfo;
import it.sapienza.damose.model.realtime.VehicleInfo;
import it.sapienza.damose.staticposition.GTFSStaticFetcher;

/**
 * Classe per gestione waypoints di fermate e veicoli.
 * Essenziale per disegnare su mappa le icone/bottoni dei veicoli/fermate su mappa
 */
public class MapManager {

    private static final CompoundPainter<JXMapViewer> compoundPainter =
            new CompoundPainter<>();

    private static void addPainter(JXMapViewer mapViewer, Painter<JXMapViewer> painter) {
        List<Painter<JXMapViewer>> list = new ArrayList<>(compoundPainter.getPainters());
        list.add(painter);
        compoundPainter.setPainters(list);
        mapViewer.setOverlayPainter(compoundPainter);
    }

    /**
     * Aggiunge waypoints per le fermate sulla mappa
     * @param stops lista di fermate
     * @param mapViewer la mappa
     * @param useOnlineData se usare dati online o offline
     * @return il painter per i waypoints
     */
    public static WaypointPainter<ButtonContainer> addWaypoints(List<Stop> stops, JXMapViewer mapViewer, boolean useOnlineData) {
        WaypointPainter<ButtonContainer> wp = new IconPrinter();
        Set<WaypointContainer> set = new HashSet<>();

        for (Stop stop : stops) {
            GeoPosition g = new GeoPosition(stop.getLat(), stop.getLon());
            WaypointContainer nwp = new WaypointContainer(stop.getStopName(), stop.getStopId(), g);
            set.add(nwp);
            mapViewer.add(nwp.getBtn());
        }

        wp.setWaypoints(set);
        addPainter(mapViewer, wp);
        return wp;
    }

    /**
     * Aggiunge waypoints solo per fermate specifiche (non tutte le fermate della linea)
     * @param stops lista di fermate specifiche da mostrare
     * @param mapViewer la mappa
     * @param useOnlineData se usare dati online o offline
     * @return il painter per i waypoints
     */
    public static WaypointPainter<ButtonContainer> addChosedWaypoints(List<Stop> stops, JXMapViewer mapViewer, boolean useOnlineData) {
        WaypointPainter<ButtonContainer> wp = new IconPrinter();
        Set<WaypointContainer> set = new HashSet<>();

        for (Stop stop : stops) {
            GeoPosition g = new GeoPosition(stop.getLat(), stop.getLon());
            WaypointContainer nwp = new WaypointContainer(stop.getStopName(), stop.getStopId(), g);
            set.add(nwp);
            mapViewer.add(nwp.getBtn());
        }

        wp.setWaypoints(set);
        addPainter(mapViewer, wp);
        return wp;
    }

    /**
     * Metodo per inserire waypoints in base a dati statici
     * @param vehicles lista veicoli
     * @param mapViewer la mappa
     */
    public static void waypointStatic(List<StaticVehicleInfo> vehicles, JXMapViewer mapViewer) {
        Set<Stop> stops = new HashSet<>();
        for (StaticVehicleInfo v : vehicles) {
            stops.addAll(GTFSStaticFetcher.getStopsByRoute(v.getRouteId()));
        }
        addWaypoints(List.copyOf(stops), mapViewer, false);
    }

    /**
     * Metodo per inserire waypoints in base ai dati realtime
     * @param vehicles lista veicoli
     * @param mapViewer la mappa
     */
    public static void waypointsOnline(List<VehicleInfo> vehicles, JXMapViewer mapViewer) {
        Set<Stop> stops = new HashSet<>();
        for (VehicleInfo v : vehicles) {
            stops.addAll(GTFSStaticFetcher.getStopsByRoute(v.getRouteId()));
        }
        addWaypoints(List.copyOf(stops), mapViewer, true);
    }

    /**
     * Metodo per inserire sulla mappa i veicoli in base ai dati real time
     * @param vehicles lista veicoli
     * @param mapViewer la mappa
     */
    public static void addOnlineVehicles(List<VehicleInfo> vehicles, JXMapViewer mapViewer) {
        WaypointPainter<ButtonContainer> vp = new IconPrinter();
        Set<VehicleContainer> set = new HashSet<>();

        for (VehicleInfo v : vehicles) {
            GeoPosition g = new GeoPosition(v.getLat(), v.getLon());
            VehicleContainer vd = new VehicleContainer(v, g);
            set.add(vd);
            mapViewer.add(vd.getBtn());

        vp.setWaypoints(set);
        addPainter(mapViewer, vp);
        }
    }

    /**
     * Metodo per inserire sulla mappa i veicoli in base ai dati statici
     * @param vehicles lista veicoli
     * @param mapViewer la mappa
     */
    public static void addOfflineVehicles(List<StaticVehicleInfo> vehicles, JXMapViewer mapViewer) {
        WaypointPainter<ButtonContainer> vp = new IconPrinter();
        Set<StaticVehicleContainer> set = new HashSet<>();

        for (StaticVehicleInfo sv : vehicles) {
            StaticVehicleContainer svd = new StaticVehicleContainer(sv.getRouteId(),sv.getPosition(),sv.getType(),sv.getHeadsign(), sv.getTargetStopName(),sv.getArrivalTime());
            set.add(svd);
            mapViewer.add(svd.getBtn());
        }

        vp.setWaypoints(set);
        addPainter(mapViewer, vp);
    }



}