package it.sapienza.damose.database.statistic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import it.sapienza.damose.database.DBConnection;
import it.sapienza.damose.model.realtime.TripDelay;
/**
 * Classe per monitoraggio servizio e statistica.
 * Fornisce informazioni sulla media del ritardo dei veicoli in circolazione, classificazione in base al ritardo,
 * affidabilità del servizio e numero di corse non effettuate
 */
public class StatisticData {
    /**
     *
     * @param delays
     */
    public static void loadDelays(List<TripDelay> delays) {
        String sql = "INSERT INTO delays (route_id, trip_id, stop_id, delaySec, hour, day, trip_status, stop_status, event_timestamp) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        long now = System.currentTimeMillis();

        try (Connection c = DBConnection.getConnection();
        		PreparedStatement stmt = c.prepareStatement(sql)) {
            c.setAutoCommit(false);

            for (TripDelay d : delays) {
                stmt.setString(1, d.getRouteId());
                stmt.setString(2, d.getTripId());
                stmt.setString(3, d.getStopId());
                stmt.setInt(4, d.getDelay());
                stmt.setInt(5, d.getHour());
                stmt.setInt(6, d.getDayOfWeek());
                stmt.setString(7, d.getTripStatus().name());
                stmt.setString(8, d.getStopStatus().name());
                stmt.setLong(9, now);
                stmt.addBatch();
            }

            stmt.executeBatch();
            c.commit();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     *
     * @param vehicles
     */

    public static double getAverageDelay(String routeId, int dayOfWeek, int hour) {
        String sql = "SELECT AVG(delaySec) as avg_delay FROM delays " +
                     "WHERE route_id = ? AND day = ? AND hour = ? " +
                     "AND trip_status = 'SCHEDULED' AND delaySec BETWEEN -300 AND 1000";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setString(1, routeId);
            stmt.setInt(2, dayOfWeek);
            stmt.setInt(3, hour);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("avg_delay");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public static double getTraffic() {
        String sql = "SELECT AVG(delaySec) as traffic FROM delays WHERE event_timestamp > ? AND trip_status = 'SCHEDULED'";
        long precHour = System.currentTimeMillis() - 3600000;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setLong(1, precHour);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
					return rs.getDouble("traffic");
				}
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }


    /**
     *
     * @return restituisce percentuale di affidabilità generale
     */
    public static double getReliability() {
        String sql = "SELECT trip_status, COUNT(DISTINCT trip_id) AS rel FROM delays " +
                     "WHERE event_timestamp > ? GROUP BY trip_status";

        long dayStart = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        double valid = 0;
        double tot = 0;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setLong(1, dayStart);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getString("trip_status");
                    int count = rs.getInt("rel");

                    tot += count;
                    if ("SCHEDULED".equals(status) || "ADDED".equals(status)) {
						valid += count;
					}
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (tot == 0) {
			return 100.0;
		}
        return (valid / tot) * 100.0;
    }

    /**
     *
     * @return map contenente percentuali divise per ritardo
     */
    public static Map<String, Integer> getPunctualityStats() {
        Map<String, Integer> stats = new HashMap<>();
        String sql = "SELECT " +
                     "COUNT(DISTINCT CASE WHEN delaySec <= 60 THEN trip_id END) as on_time, " +
                     "COUNT(DISTINCT CASE WHEN delaySec > 60 AND delaySec <= 300 THEN trip_id END) as late, " +
                     "COUNT(DISTINCT CASE WHEN delaySec > 300 THEN trip_id END) as very_late " +
                     "FROM delays WHERE event_timestamp > ? AND trip_status = 'SCHEDULED'";

        long dayStart = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();

        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setLong(1, dayStart);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    stats.put("ON_TIME", rs.getInt("on_time"));
                    stats.put("LATE", rs.getInt("late"));
                    stats.put("VERY_LATE", rs.getInt("very_late"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }

    /**
     *
     * @return restituisce il totale delle interruzioni
     */
    public static int getInterruptions() {
        String sql = "SELECT COUNT(DISTINCT trip_id) as interruptions FROM delays " +
                     "WHERE event_timestamp > ? AND (trip_status = 'CANCELLED' OR stop_status = 'SKIPPED')";

        long dayStart = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setLong(1, dayStart);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
					return rs.getInt("interruptions");
				}

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}