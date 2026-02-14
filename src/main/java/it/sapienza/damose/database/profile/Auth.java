package it.sapienza.damose.database.profile;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.sapienza.damose.database.DBConnection;
/**
 * Classe per gestione autenticazione
 * Registrazione = crea utenza
 * Login = restituisce utenza
 * Presente possibilità di modificare le credenziali
 */
public class Auth {

	/*
	 * @param username -> nome utente
	 * @param psw -> password utente
	 * @return valore per indicare se utenza creato con successo, se già esistente o se errore nel procedimento
	 */
    public static int register(String username, String psw) {
        String hashpsw = hashPassword(psw);
        String sql = "INSERT INTO users(username, password) VALUES(?,?)";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

        	stmt.setString(1, username);
        	stmt.setString(2, hashpsw);
        	stmt.executeUpdate();
            return 0;

        } catch (SQLException e) {
            if (e.getMessage().toUpperCase().contains("UNIQUE")) {
                return -2; // impossibile creare: esiste già un username chiamato in quel modo
            }
            e.printStackTrace();
            return -1;
        }
    }

	/*
	 * @param username -> nome utente
	 * @param psw -> password utente
	 * @return ritorna utenza se presente
	 */
    public static User login(String username, String psw) throws SQLException {
        String hashpsw = hashPassword(psw);
        String sql = "SELECT id, username FROM users WHERE username = ? AND password = ?";

        try (Connection c = DBConnection.getConnection();
        		PreparedStatement stmt = c.prepareStatement(sql)) {

        	stmt.setString(1, username);
        	stmt.setString(2, hashpsw);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new User(rs.getInt("id"), rs.getString("username"));
            }
        }
        return null;
    }

    /**
	 * @param psw password utente
	 * @return ritorna la password hashata
	 */
    private static String hashPassword(String psw) {
        return String.valueOf(psw.hashCode());
    }

    /**
     * Metodo per modificare l'utenza
     *
	 * @param oldUser nome utente da sostituire
	 * @param oldPsw password da sostituire
	 * @param newUser nome utente nuovo
	 * @param newPsw nuova password
	 * @return ritorna valore se utenza modificata con successo, se username già presente, se non aggiornata o se problematica interna
	 */
    public static int updateUsr(int userId, String newUser, String newPsw) {
        String newHash = hashPassword(newPsw);
        String sql = "UPDATE users SET username = ?, password = ? WHERE id = ?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setString(1, newUser);
            stmt.setString(2, newHash);
            stmt.setInt(3, userId);

            int updated = stmt.executeUpdate();

            return (updated == 1) ? 0 : -3;

        } catch (SQLException e) {
            if (e.getMessage().toUpperCase().contains("UNIQUE")) {
				return -2;
			}
            e.printStackTrace();
            return -1;
        }
    }

}