package it.sapienza.damose.modeltest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.jxmapviewer.viewer.GeoPosition;

import it.sapienza.damose.database.profile.User;
import it.sapienza.damose.model.Calendar;
import it.sapienza.damose.model.Route;
import it.sapienza.damose.model.Stop;
import it.sapienza.damose.model.StopTime;
import it.sapienza.damose.model.Trip;
import it.sapienza.damose.model.offline.StaticVehicleInfo;
import it.sapienza.damose.model.realtime.TripDelay;
import it.sapienza.damose.model.realtime.VehicleInfo;
import it.sapienza.damose.realtimefetch.SeatsStatus;
import it.sapienza.damose.realtimefetch.TripStatusCodes;

public class ModelTest {

    @Test
    public void testTrip() {
        Trip trip = new Trip("T1", "R1", "S1", "Headsign", 0, "H1");
        assertEquals("T1", trip.getTripId());
        assertEquals("R1", trip.getRouteId());
        assertEquals("S1", trip.getServiceId());
        assertEquals("Headsign", trip.getHeadsign());
        assertEquals(0, trip.getDirection());
        assertEquals("H1", trip.getShapeId());
    }

    @Test
    public void testStopTime() {
        LocalTime arrival = LocalTime.of(12, 00);
        LocalTime departure = LocalTime.of(12, 05);
        StopTime stopTime = new StopTime("T1", arrival, departure, "ST1", 1);
        assertEquals("T1", stopTime.getTripId());
        assertEquals(arrival, stopTime.getArrivalTime());
        assertEquals(departure, stopTime.getDepartureTime());
        assertEquals("ST1", stopTime.getStopId());
        assertEquals(1, stopTime.getStopSequence());
    }

    @Test
    public void testStop() {
        Stop stop = new Stop("ST1", "Termini", 41.0000, 12.5000);
        assertEquals("ST1", stop.getStopId());
        assertEquals("Termini", stop.getStopName());
        assertEquals(41.0000, stop.getLat());
        assertEquals(12.5000, stop.getLon());
    }

    @Test
    public void testRoute() {
        Route route = new Route("1", "R1", "route1", (short) 3);
        assertEquals("1", route.getRouteId());
        assertEquals("R1", route.getShortName());
        assertEquals("route1", route.getLongName());
        assertEquals((short) 3, route.getRouteType());
    }

    @Test
    public void testCalendar() {
        LocalDate date = LocalDate.of(2026, 02, 11);
        Calendar calendar = new Calendar("S1", date, 1);
        assertEquals("S1", calendar.getServiceId());
        assertEquals(date, calendar.getDate());
        assertEquals(1, calendar.getException());
    }

    @Test
    public void testStaticVehicleInfo() {
        GeoPosition pos = new GeoPosition(42.0000, 13.0000);
        LocalTime arrival = LocalTime.of(12, 0);
        StaticVehicleInfo svi = new StaticVehicleInfo("R1", "Route1", "T1", "headsign", pos, "StopA", "StopB", "S2", arrival, (short) 3);
        assertEquals("R1", svi.getRouteId());
        assertEquals("Route1", svi.getRouteName());
        assertEquals("T1", svi.getTripId());
        assertEquals("headsign", svi.getHeadsign());
        assertEquals(pos, svi.getPosition());
        assertEquals("StopA", svi.getCurrentStopName());
        assertEquals("StopB", svi.getTargetStopName());
        assertEquals("S2", svi.getTargetStopId());
        assertEquals(arrival, svi.getArrivalTime());
        assertEquals((short) 3, svi.getType());
    }

    @Test
    public void testVehicleInfo() {
        VehicleInfo vi = new VehicleInfo("V1", "R1", "T1", 12.0, 41.0, 1L, 1, "ST1", "Termini", (short) 3, SeatsStatus.MANY_SEATS_AVAILABLE);
        assertEquals("V1", vi.getVehicleId());
        assertEquals("R1", vi.getRouteId());
        assertEquals("T1", vi.getTripId());
        assertEquals(12.0, vi.getLon());
        assertEquals(41.0, vi.getLat());
        assertEquals(1L, vi.getTimestamp());
        assertEquals(1, vi.getDirection());
        assertEquals("ST1", vi.getStopId());
        assertEquals("Termini", vi.getHeadSign());
        assertEquals((short) 3, vi.getType());
        assertEquals(SeatsStatus.MANY_SEATS_AVAILABLE, vi.getStatus());
    }

    @Test
    public void testTripDelay() {
        TripDelay td = new TripDelay("R1", "T1", "ST1", 100, 10, 1, TripStatusCodes.SCHEDULED, TripStatusCodes.SCHEDULED, 1L);
        assertEquals("R1", td.getRouteId());
        assertEquals("T1", td.getTripId());
        assertEquals("ST1", td.getStopId());
        assertEquals(100, td.getDelay());
        assertEquals(1, td.getDayOfWeek());
        assertEquals(TripStatusCodes.SCHEDULED, td.getTripStatus());
        assertEquals(TripStatusCodes.SCHEDULED, td.getStopStatus());
        assertEquals(1L, td.getTime());
    }

    @Test
    public void testUser() {
        User user = new User(1, "MarioRossi");
        assertEquals(1, user.getId());
        assertEquals("MarioRossi", user.getUsername());
    }
}