package it.sapienza.damose.mapviewtest;

import java.util.List;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.GeoPosition;

import it.sapienza.damose.mapview.StaticMap;
import it.sapienza.damose.mapview.waypoint.MapManager;
import it.sapienza.damose.model.offline.StaticVehicleInfo;
import it.sapienza.damose.staticposition.GTFSStaticFetcher;
import it.sapienza.damose.staticposition.StaticVehicleFinder;


public class StaticMain {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            GTFSStaticFetcher.init();

            JFrame frame = new JFrame("Prova RealTimeMap");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setSize(800, 600);

            StaticMap sm = new StaticMap();
            frame.add(sm);
            JXMapViewer map = sm.getMap();
            GeoPosition rome = new GeoPosition(41.9028, 12.4964);
            map.setAddressLocation(rome);
            map.setZoom(7);
            List<StaticVehicleInfo> list = StaticVehicleFinder.getByRouteId("3");
            MapManager.addOfflineVehicles(list, map);
            MapManager.waypointStatic(list, map);
            frame.setVisible(true);
        });
    }
}