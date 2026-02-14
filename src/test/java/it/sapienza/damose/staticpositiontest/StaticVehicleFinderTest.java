package it.sapienza.damose.staticpositiontest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.util.ArrayList;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import it.sapienza.damose.staticposition.GTFSStaticFetcher;
import it.sapienza.damose.staticposition.StaticVehicleFinder;

class StaticVehicleFinderTest {

    @BeforeAll
    static void setup() {
        assertDoesNotThrow(GTFSStaticFetcher::init);
    }

    @Test
    void test() {
        assertDoesNotThrow(() -> {
            StaticVehicleFinder.getAll();
            StaticVehicleFinder.getByRouteName("3");
            StaticVehicleFinder.getByRouteName(null);
            StaticVehicleFinder.getByRouteId("3");
            StaticVehicleFinder.getByRouteId(null);
            StaticVehicleFinder.getByStopName("RETI");
            StaticVehicleFinder.getByStopName(null);
            StaticVehicleFinder.getByStopId("71287");
            StaticVehicleFinder.getByStopId(null);
            StaticVehicleFinder.getByArea(new ArrayList<>(), 0.0, 0.0, 10.0, 10.0);
            StaticVehicleFinder.findByStopName(new ArrayList<>(), "RETI");
            StaticVehicleFinder.findByStopName(null, null);
        });
    }
}