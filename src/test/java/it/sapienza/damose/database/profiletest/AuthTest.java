package it.sapienza.damose.database.profiletest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import it.sapienza.damose.database.DBConnection;
import it.sapienza.damose.database.profile.Auth;
import it.sapienza.damose.database.profile.User;

public class AuthTest {


    @AfterEach
    public void DeleteAll() throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement("DELETE FROM users WHERE username LIKE ?")) {
            stmt.setString(1, "test%");
            stmt.executeUpdate();
        }
    }


    @Test
    public void testRegister() {
        int result = Auth.register("testUser", "password123");
        assertEquals(0, result);
    }


    @Test
    public void testRegisterDuplicate() {
        Auth.register("testUser", "password123");
        int result = Auth.register("testUser", "password321");
        assertEquals(-2, result);
    }


    @Test
    public void testLogin() throws SQLException {
        Auth.register("testUser", "password123");
        User user = Auth.login("testUser", "password123");
        assertNotNull(user);
        assertEquals("testUser", user.getUsername());
    }


    @Test
    public void testLoginNotExist() throws SQLException {
        User user = Auth.login("test", "password");
        assertNull(user);
    }

    @Test
    public void testUpdateUser() {
        Auth.register("testusr", "oldPass");
        User usr = null;
		try {
			usr = Auth.login("testusr", "oldPass");
		} catch (SQLException e) {
			e.printStackTrace();
		}
        int result = Auth.updateUsr(usr.getId(), "testNewUser", "newPass");
        assertEquals(0, result);
    }

}