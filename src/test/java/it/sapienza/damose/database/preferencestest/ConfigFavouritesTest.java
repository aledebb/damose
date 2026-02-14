package it.sapienza.damose.database.preferencestest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.sapienza.damose.database.DBConnection;
import it.sapienza.damose.database.preferences.ConfigFavourites;
import it.sapienza.damose.database.profile.Auth;
import it.sapienza.damose.database.profile.User;


public class ConfigFavouritesTest {

    private ConfigFavourites config;
    private User testUser;
    private final String user = "test";
    private final String pass = "pass";


    @BeforeEach
    public void setUp() throws SQLException {
        config = new ConfigFavourites();
        Auth.register(user, pass);
        testUser = Auth.login(user, pass);
    }


    @AfterEach
    public void DeleteAll() throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            try (PreparedStatement stmt = c.prepareStatement("DELETE FROM stops WHERE username = ?")) {
                stmt.setString(1, user);
                stmt.executeUpdate();
            }
            try (PreparedStatement stmt = c.prepareStatement("DELETE FROM routes WHERE username = ?")) {
                stmt.setString(1, user);
                stmt.executeUpdate();
            }
            try (PreparedStatement stmt = c.prepareStatement("DELETE FROM users WHERE username = ?")) {
                stmt.setString(1, user);
                stmt.executeUpdate();
            }
        }
    }


    @Test
    public void testAddStop() throws SQLException {
        String stopId = "71285";
        boolean result = config.addStop(testUser, stopId);
        assertTrue(result);

        List<String> stops = config.getStops(testUser);
        assertTrue(stops.contains(stopId));
    }


    @Test
    public void testRemoveStop() throws SQLException {
        String stopId = "71285";
        config.addStop(testUser, stopId);

        boolean result = config.removeStop(testUser, stopId);
        assertTrue(result);

        List<String> stops = config.getStops(testUser);
        assertFalse(stops.contains(stopId));
    }

    /**
     * Verifica ritorno fermate preferite
     * @throws SQLException in caso di errori di database
     */
    @Test
    public void testGetStops() throws SQLException {
        config.addStop(testUser, "stopA");
        config.addStop(testUser, "stopB");

        List<String> stops = config.getStops(testUser);
        assertEquals(2, stops.size());
        assertTrue(stops.contains("stopA"));
        assertTrue(stops.contains("stopB"));
    }

    /**
     * Verifica aggiunta linea ai preferiti
     * @throws SQLException in caso di errori di database
     */
    @Test
    public void testAddRoute() throws SQLException {
        String routeId = "71";
        boolean result = config.addRoute(testUser, routeId);
        assertTrue(result);

        List<String> routes = config.getRoutes(testUser);
        assertTrue(routes.contains(routeId));
    }

    /**
     * Verifica rimozione linea
     * @throws SQLException in caso di errori di database
     */
    @Test
    public void testRemoveRoute() throws SQLException {
        String routeId = "71";
        config.addRoute(testUser, routeId);

        boolean result = config.removeRoute(testUser, routeId);
        assertTrue(result);

        List<String> routes = config.getRoutes(testUser);
        assertFalse(routes.contains(routeId));
    }

    /**
     * Verifica ritorno lista linee preferite
     * @throws SQLException in caso di errori di database
     */
    @Test
    public void testGetRoutes() throws SQLException {
        config.addRoute(testUser, "routeA");
        config.addRoute(testUser, "routeB");
        List<String> routes = config.getRoutes(testUser);
        assertEquals(2, routes.size());
        assertTrue(routes.contains("routeA"));
        assertTrue(routes.contains("routeB"));
    }
}