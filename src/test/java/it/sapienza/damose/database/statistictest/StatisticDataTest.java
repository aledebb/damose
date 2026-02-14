package it.sapienza.damose.database.statistictest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.sapienza.damose.database.DBConnection;
import it.sapienza.damose.database.statistic.StatisticData;

public class StatisticDataTest {


    @BeforeEach
    public void setUp() throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(
                "INSERT INTO delays (route_id, trip_id, stop_id, delaySec, hour, day, trip_status, stop_status, event_timestamp) " +"VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            long now = System.currentTimeMillis();

            // Prima prova in orario
            stmt.setString(1, "100");
            stmt.setString(2, "trip1");
            stmt.setString(3, "stop1");
            stmt.setInt(4, 0);
            stmt.setInt(5, 12);
            stmt.setInt(6, 1);
            stmt.setString(7, "SCHEDULED");
            stmt.setString(8, "SCHEDULED");
            stmt.setLong(9, now);
            stmt.addBatch();

            // Ritardo lieve
            stmt.setString(1, "100");
            stmt.setString(2, "trip2");
            stmt.setString(3, "stop2");
            stmt.setInt(4, 120);
            stmt.setInt(5, 12);
            stmt.setInt(6, 1);
            stmt.setString(7, "SCHEDULED");
            stmt.setString(8, "SCHEDULED");
            stmt.setLong(9, now);
            stmt.addBatch();

            // Ritardo grave
            stmt.setString(1, "100");
            stmt.setString(2, "trip3");
            stmt.setString(3, "stop3");
            stmt.setInt(4, 400);
            stmt.setInt(5, 12);
            stmt.setInt(6, 1);
            stmt.setString(7, "SCHEDULED");
            stmt.setString(8, "SCHEDULED");
            stmt.setLong(9, now);
            stmt.addBatch();

            // Cancellata
            stmt.setString(1, "404");
            stmt.setString(2, "trip4");
            stmt.setString(3, "stop4");
            stmt.setInt(4, 0);
            stmt.setInt(5, 12);
            stmt.setInt(6, 1);
            stmt.setString(7, "CANCELLED");
            stmt.setString(8, "SKIPPED");
            stmt.setLong(9, now);
            stmt.addBatch();
            stmt.executeBatch();
        }
    }


    @AfterEach
    public void DeleteAll() throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            try (PreparedStatement stmt = c.prepareStatement("DELETE FROM delays")) {
                stmt.executeUpdate();
            }
            try (PreparedStatement stmt = c.prepareStatement("DELETE FROM vehicles")) {
                stmt.executeUpdate();
            }
        }
    }

    @Test
    public void testGetAverageDelay() {
        double avg = StatisticData.getAverageDelay("100", 1, 12);
        assertEquals(173.33, avg, 0.01);
    }


    @Test
    public void testGetTraffic() {
        double traffic = StatisticData.getTraffic();
        assertTrue(traffic > 0);
    }


    @Test
    public void testGetReliability() {
        double reliability = StatisticData.getReliability();
        assertEquals(75.0, reliability, 0.1);
    }


    @Test
    public void testGetPunctualityStats() {
        Map<String, Integer> stats = StatisticData.getPunctualityStats();
        assertEquals(1, stats.get("ON_TIME"));
        assertEquals(1, stats.get("LATE"));
        assertEquals(1, stats.get("VERY_LATE"));
    }


    @Test
    public void testGetServiceInterruptions() {
        // Abbiamo inserito 1 trip con stato CANCELLED
        int interruptions = StatisticData.getInterruptions();
        assertEquals(1, interruptions);
    }
}