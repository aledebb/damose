package it.sapienza.damose.database.profile;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.sapienza.damose.database.DBConnection;

/**
 * Gestisce il salvataggio e caricamento delle immagini profilo dal database
 * (classe ideata dal collega)
 */
public class ProfileImageManager {

    /**
     * Salva il percorso dell'immagine profilo dell'utente
     */
    public static boolean saveProfileImage(User user, String imagePath) {
        String checkSql = "SELECT COUNT(*) FROM profile_images WHERE username = ?";
        String insertSql = "INSERT INTO profile_images (username, image_path) VALUES (?, ?)";
        String updateSql = "UPDATE profile_images SET image_path = ? WHERE username = ?";

        try (Connection c = DBConnection.getConnection()) {
            // Controlla se esiste già un'immagine per questo utente
            try (PreparedStatement checkStmt = c.prepareStatement(checkSql)) {
                checkStmt.setString(1, user.getUsername());
                ResultSet rs = checkStmt.executeQuery();

                boolean exists = rs.next() && rs.getInt(1) > 0;

                if (exists) {
                    // Aggiorna
                    try (PreparedStatement updateStmt = c.prepareStatement(updateSql)) {
                        updateStmt.setString(1, imagePath);
                        updateStmt.setString(2, user.getUsername());
                        return updateStmt.executeUpdate() > 0;
                    }
                } else {
                    // Inserisci
                    try (PreparedStatement insertStmt = c.prepareStatement(insertSql)) {
                        insertStmt.setString(1, user.getUsername());
                        insertStmt.setString(2, imagePath);
                        return insertStmt.executeUpdate() > 0;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Errore nel salvataggio dell'immagine profilo: " + e.getMessage());
            return false;
        }
    }

    /**
     * Carica il percorso dell'immagine profilo dell'utente
     */
    public static String loadProfileImage(User user) {
        String sql = "SELECT image_path FROM profile_images WHERE username = ?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString("image_path");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Errore nel caricamento dell'immagine profilo: " + e.getMessage());
        }

        return null; // Nessuna immagine salvata
    }

    /**
     * Elimina l'immagine profilo dell'utente
     */
    public static boolean deleteProfileImage(User user) {
        String sql = "DELETE FROM profile_images WHERE username = ?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Errore nell'eliminazione dell'immagine profilo: " + e.getMessage());
            return false;
        }
    }
}