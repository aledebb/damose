package it.sapienza.damose.databasetest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.sapienza.damose.database.DBConnection;

class DBConnectionTest {

    private Connection connection;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DBConnection.getConnection();
        assertNotNull(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null && !connection.isClosed()) {
			connection.close();
		}
    }


    @Test
    void testGetConnection() throws SQLException {
        assertFalse(connection.isClosed());
    }

    @Test
    void testInitDBCreatesTables() throws SQLException {
        Statement stmt = connection.createStatement();
        assertTrue(tableExists(stmt, "users"));
        assertTrue(tableExists(stmt, "stops"));
        assertTrue(tableExists(stmt, "routes"));
        assertTrue(tableExists(stmt, "delays"));
        assertTrue(tableExists(stmt, "profile_images"));
    }


    @Test
    void testResetDelays() throws SQLException {
        DBConnection.resetDelays();
        Statement stmt = connection.createStatement();
        assertTrue(tableExists(stmt, "delays"));

        ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM delays");
        rs.next();
        assertEquals(0, rs.getInt(1));
    }



    private boolean tableExists(Statement stmt, String tableName) throws SQLException {
        ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='" + tableName + "'");
        return rs.next();
    }
}
