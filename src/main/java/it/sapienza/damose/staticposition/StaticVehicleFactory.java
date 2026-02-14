package it.sapienza.damose.staticposition;

import java.time.LocalTime;
import java.util.Map;

import org.jxmapviewer.viewer.GeoPosition;

import it.sapienza.damose.model.Route;
import it.sapienza.damose.model.Stop;
import it.sapienza.damose.model.StopTime;
import it.sapienza.damose.model.Trip;
import it.sapienza.damose.model.offline.StaticVehicleInfo;
/**
 * classe factory per creare oggetti StaticVehicleInfo
 */
public class StaticVehicleFactory {

    private static final Map<String, Route> routesMap = GTFSStaticFetcher.getRoutesMap();
    private static final Map<String, Stop> stopsMap = GTFSStaticFetcher.getStopsMap();
    /**
     * Costruire i nostri oggetti veicoli basati su dati statici
     *
     * @param trip
     * @param currentStopTime tempo della fermata attuale
     * @param targetStopTime  tempo della prossima fermata
     * @param arrivalTime temo di arrivo
     * @return
     */
    public static StaticVehicleInfo build(Trip trip,  StopTime currentStopTime, StopTime targetStopTime, LocalTime arrivalTime) {

        Route route = routesMap.get(trip.getRouteId());
        Stop curr = (currentStopTime != null) ? stopsMap.get(currentStopTime.getStopId()) : null;
        Stop target = (targetStopTime != null) ? stopsMap.get(targetStopTime.getStopId()) : null;
        String routeName = (route != null) ? route.getShortName() : " ";
        short routeType = (route != null) ? route.getRouteType() : 3;
        GeoPosition pos = (curr != null) ? new GeoPosition(curr.getLat(), curr.getLon()) : new GeoPosition(0, 0);
        String currName = (curr != null) ? curr.getStopName() : " ";
        String targetName = (target != null) ? target.getStopName() : " ";

        return new StaticVehicleInfo(trip.getRouteId(), routeName, trip.getTripId(),trip.getHeadsign(),pos,currName,
        		targetName, target.getStopId(),arrivalTime, routeType
        );
    }

}