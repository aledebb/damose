package it.sapienza.damose.staticpositiontest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.jxmapviewer.viewer.GeoPosition;

import it.sapienza.damose.model.Route;
import it.sapienza.damose.model.Stop;
import it.sapienza.damose.model.Trip;
import it.sapienza.damose.model.offline.StaticVehicleInfo;

class StaticVehicleFactoryTest {

    @Test
    void testBuildDirectlyWithValidData() {
        Route route = new Route("route1", "R1", "route1", (short) 1);
        Stop stop1 = new Stop("stop1", "Stop1", 40.0, 12.0);
        Stop stop2 = new Stop("stop2", "Stop2", 50, 13.0);
        Trip trip = new Trip("trip1", "route1", "service1", "Downtown", 0, "shape1");
        LocalTime arrivalTime = LocalTime.of(10, 30);

        StaticVehicleInfo vehicle = new StaticVehicleInfo(
                trip.getRouteId(),
                route.getShortName(),
                trip.getTripId(),
                trip.getHeadsign(),
                new GeoPosition(stop1.getLat(), stop1.getLon()),
                stop1.getStopName(),
                stop2.getStopName(),
                stop2.getStopId(),
                arrivalTime,
                route.getRouteType()
        );

        assertEquals("route1", vehicle.getRouteId());
        assertEquals("R1", vehicle.getRouteName());
        assertEquals("trip1", vehicle.getTripId());
        assertEquals("Downtown", vehicle.getHeadsign());
        assertEquals("Stop1", vehicle.getCurrentStopName());
        assertEquals("Stop2", vehicle.getTargetStopName());
        assertEquals("stop2", vehicle.getTargetStopId());
        assertEquals(10, vehicle.getArrivalTime().getHour());
        assertEquals(30, vehicle.getArrivalTime().getMinute());
        assertEquals(40.0, vehicle.getPosition().getLatitude());
        assertEquals(12.0, vehicle.getPosition().getLongitude());
        assertEquals(1, vehicle.getType());
    }

}

