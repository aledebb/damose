package it.sapienza.damose.realtimefetchtest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import it.sapienza.damose.model.realtime.TripDelay;
import it.sapienza.damose.model.realtime.VehicleInfo;
import it.sapienza.damose.realtimefetch.RealTimeData;
import it.sapienza.damose.realtimefetch.SeatsStatus;
import it.sapienza.damose.realtimefetch.TripStatusCodes;

class RealTimeDataTest {

	@Test
    public void testRealTimeData() {
        List<VehicleInfo> vehicles = new ArrayList<>();
        vehicles.add(new VehicleInfo("V1", "R1", "T1", 41.0, 12.0, 1L, 1, "ST1", "Verano", (short) 3, SeatsStatus.MANY_SEATS_AVAILABLE));
        List<TripDelay> delays = new ArrayList<>();
        delays.add(new TripDelay("R1", "T1", "ST1", 300, 14, 3, TripStatusCodes.SCHEDULED, TripStatusCodes.SCHEDULED, 1L));
        RealTimeData.updateData(vehicles, delays);

        assertEquals(vehicles, RealTimeData.getVehicles());
        assertEquals(delays, RealTimeData.getDelays());
    }
}
