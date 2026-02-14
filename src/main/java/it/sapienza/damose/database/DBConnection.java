package it.sapienza.damose.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 *  Classe per connessione al database (per statistica, archiviazione, monitoraggio e autenticazione)
 *  Per il database usiamo SQL LITE
 */
public class DBConnection {
    private static final String DB_URL = "jdbc:sqlite:damose.db";

    /**
     * metodo per connessione al database
     *
     * @return ritorna la connessione al database
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }

        Connection c = DriverManager.getConnection(DB_URL);
        initDB();
        return c;
    }

    /**
     * metodo per controllare se il database è presente/tutte tabelle presenti e in caso procedere alla creazione di esse
     */
    public static void initDB() throws SQLException {
        String users = "CREATE TABLE IF NOT EXISTS users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT NOT NULL UNIQUE, "
                + "password TEXT NOT NULL)";

        String stops = "CREATE TABLE IF NOT EXISTS stops ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT, "
                + "stop_id TEXT NOT NULL, "
                + "FOREIGN KEY(username) REFERENCES users(username))";

        String routes = "CREATE TABLE IF NOT EXISTS routes ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT, "
                + "route_id TEXT NOT NULL, "
                + "FOREIGN KEY(username) REFERENCES users(username))";

        String profileImages = "CREATE TABLE IF NOT EXISTS profile_images ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT NOT NULL UNIQUE, "
                + "image_path TEXT NOT NULL, "
                + "FOREIGN KEY(username) REFERENCES users(username))";

        String delays = "CREATE TABLE IF NOT EXISTS delays ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "route_id TEXT NOT NULL, "
                + "trip_id TEXT NOT NULL, "
                + "stop_id TEXT NOT NULL, "
                + "delaySec INTEGER NOT NULL, "
                + "hour INTEGER NOT NULL, "
                + "day INTEGER NOT NULL, "
                + "trip_status TEXT NOT NULL, "
                + "stop_status TEXT NOT NULL, "
                + "event_timestamp INTEGER NOT NULL)";



        try (Connection c = DriverManager.getConnection(DB_URL);
             Statement stmt = c.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
            stmt.execute(users);
            stmt.execute(stops);
            stmt.execute(routes);
            stmt.execute(profileImages);
            stmt.execute(delays);
        }
    }

    /**
     * metodo usato per eliminare la tabella di delay (utility)
     */
    public static void resetDelays() {
        try (Connection c = getConnection();
             Statement stmt = c.createStatement()) {

            stmt.execute("DROP TABLE IF EXISTS delays");

            String delays = "CREATE TABLE delays ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "route_id TEXT NOT NULL, "
                    + "trip_id TEXT NOT NULL, "
                    + "stop_id TEXT NOT NULL, "
                    + "delaySec INTEGER NOT NULL, "
                    + "hour INTEGER NOT NULL, "
                    + "day INTEGER NOT NULL, "
                    + "trip_status TEXT NOT NULL, "
                    + "stop_status TEXT NOT NULL, "
                    + "event_timestamp INTEGER NOT NULL)";

            stmt.execute(delays);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}