package it.sapienza.damose.mapviewtest;

import java.util.List;

import javax.swing.JFrame;
import javax.swing.WindowConstants;

import org.jxmapviewer.JXMapViewer;

import it.sapienza.damose.mapview.RealTimeMap;
import it.sapienza.damose.mapview.waypoint.MapManager;
import it.sapienza.damose.model.realtime.VehicleInfo;
import it.sapienza.damose.realtimefetch.RealTimeData;
import it.sapienza.damose.realtimefetch.RealTimeScheduler;
import it.sapienza.damose.realtimeposition.VehicleFinder;
import it.sapienza.damose.staticposition.GTFSStaticFetcher;

public class RealTimeMapTest {

    public static void main(String[] args) {

    		GTFSStaticFetcher.init();
        	RealTimeScheduler r = new RealTimeScheduler();

        	r.start();
        	try {
        		Thread.sleep(5000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
            JFrame frame = new JFrame("Prova RealTimeMap");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setSize(800, 600);
            RealTimeMap realTimeMap = new RealTimeMap();
            frame.add(realTimeMap);
            JXMapViewer map = realTimeMap.getMap();

            System.out.println(RealTimeData.getVehicles().size());
            List<VehicleInfo> list1 = VehicleFinder.getAll();
            List<VehicleInfo> list2 = VehicleFinder.getByStopName("Verano");
            MapManager.addOnlineVehicles(list2, map);
            MapManager.waypointsOnline(list2, map);
            r.stop();
            frame.setVisible(true);
    }
}
