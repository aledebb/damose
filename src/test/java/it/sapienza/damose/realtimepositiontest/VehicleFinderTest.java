package it.sapienza.damose.realtimepositiontest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.util.ArrayList;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import it.sapienza.damose.realtimefetch.RealTimeData;
import it.sapienza.damose.realtimefetch.RealTimeScheduler;
import it.sapienza.damose.realtimeposition.VehicleFinder;
import it.sapienza.damose.staticposition.GTFSStaticFetcher;

class VehicleFinderTest {

    @BeforeAll
    static void setup() {
        assertDoesNotThrow(() -> {
            GTFSStaticFetcher.init();
            RealTimeScheduler r = new RealTimeScheduler();
            r.start();
            Thread.sleep(1000);
            RealTimeData.updateData(new ArrayList<>(), new ArrayList<>());
        });
    }

    @Test
    void testMethodsExecution() {
        assertDoesNotThrow(() -> {
            VehicleFinder.getAll();
            VehicleFinder.getByRouteId("3");
            VehicleFinder.getByRouteId(null);
            VehicleFinder.getByRouteName("3");
            VehicleFinder.getByRouteName(null);
            VehicleFinder.getByStopId("71287");
            VehicleFinder.getByStopId(null);
            VehicleFinder.getByStopName("RETI");
            VehicleFinder.getByStopName(null);
            VehicleFinder.getByArea(new ArrayList<>(), 0.0, 0.0, 10.0, 10.0);
        });
    }
}