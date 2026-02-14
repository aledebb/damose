package it.sapienza.damose.realtimefetchtest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import it.sapienza.damose.model.realtime.TripDelay;
import it.sapienza.damose.model.realtime.VehicleInfo;
import it.sapienza.damose.realtimefetch.GTFSFetcher;
import it.sapienza.damose.staticposition.GTFSStaticFetcher;

public class GTFSFetcherTest {

    @BeforeAll
    public static void setup() {
        GTFSStaticFetcher.init();
    }

    @Test
    public void testFetchVehiclePositions() {
        List<VehicleInfo> vehicles = GTFSFetcher.fetchVehiclePositions();
        assertNotNull(vehicles);
        if (!vehicles.isEmpty()) {
            VehicleInfo v = vehicles.get(0);
            assertNotNull(v.getVehicleId());
            assertNotNull(v.getRouteId());
        }
    }

    @Test
    public void testFetchTripUpdates() {
        List<TripDelay> delays = GTFSFetcher.fetchTripUpdates();
        assertNotNull(delays);
        if (!delays.isEmpty()) {
            TripDelay d = delays.get(0);
            assertNotNull(d.getTripId());
            assertNotNull(d.getTripStatus());
        }
    }
}