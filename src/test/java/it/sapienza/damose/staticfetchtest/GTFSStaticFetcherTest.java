package it.sapienza.damose.staticfetchtest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import it.sapienza.damose.model.Calendar;
import it.sapienza.damose.model.Route;
import it.sapienza.damose.model.Stop;
import it.sapienza.damose.model.StopTime;
import it.sapienza.damose.model.Trip;
import it.sapienza.damose.staticposition.GTFSStaticFetcher;

public class GTFSStaticFetcherTest {

    @BeforeAll
    public static void setup() {
        GTFSStaticFetcher.init();
    }

    @Test
    public void testModels() {
        assertNotNull(GTFSStaticFetcher.getStops());
        assertNotNull(GTFSStaticFetcher.getRoutes());
        assertNotNull(GTFSStaticFetcher.getTrips());
        assertNotNull(GTFSStaticFetcher.getStopTimes());
        assertNotNull(GTFSStaticFetcher.getCalendars());
    }

    @Test
    public void testMaps() {
        assertNotNull(GTFSStaticFetcher.getStopsMap());
        assertNotNull(GTFSStaticFetcher.getRoutesMap());
        assertNotNull(GTFSStaticFetcher.getTripsMap());
        assertNotNull(GTFSStaticFetcher.getCalendarsMap());
    }

    @Test
    public void testStopTimesByHour() {
        Map<Integer, List<StopTime>> byHour = GTFSStaticFetcher.getStopTimesByHour();
        assertNotNull(byHour);
    }

    @Test
    public void testGetRouteName() {
        List<Trip> trips = GTFSStaticFetcher.getTrips();
        if (!trips.isEmpty()) {
            String tripId = trips.get(0).getTripId();
            String name = GTFSStaticFetcher.getRouteName(tripId);
            assertNotNull(name);
        }
    }

    @Test
    public void testGetStopsByRoute() {
        List<Route> routes = GTFSStaticFetcher.getRoutes();
        if (!routes.isEmpty()) {
            String routeId = routes.get(0).getRouteId();
            List<Stop> routeStops = GTFSStaticFetcher.getStopsByRoute(routeId);
            assertNotNull(routeStops);
        }
    }

    @Test
    public void testServiceActivity() {
        List<Calendar> cals = GTFSStaticFetcher.getCalendars();
        if (!cals.isEmpty()) {
            String serviceId = cals.get(0).getServiceId();
            GTFSStaticFetcher.isServiceActive(serviceId);
        }
    }
}