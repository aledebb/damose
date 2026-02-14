package it.sapienza.damose.database.preferences;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.sapienza.damose.database.DBConnection;
import it.sapienza.damose.database.profile.User;

/**
 * Gestione delle fermate e linee preferite dell'utente.
 * Un utente potrà aggiungere linee/fermate ai preferiti, rimuoverle e riottenerle ogni volta che logga
 * (!!) il salvataggio delle linee non è stato realizzato graficamente
 */
public class ConfigFavourites {

    /**
     * Aggiunge una fermata preferita per l'utente
     *
     * @param usr l'utente a cui associare la fermata
     * @param stopId l'id della fermata
     * @return true se l'inserimento è avvenuto con successo, false altrimenti
     * @throws SQLException se si verifica un errore di accesso al database
     */
    public boolean addStop(User usr, String stopId) throws SQLException {
        return saveData("stops", "stop_id", usr.getUsername(), stopId);
    }

    /**
     * Rimuove una fermata preferita associata all'utente
     *
     * @param usr l'utente a cui rimuovere la fermata
     * @param stopId l'id della fermata
     * @return true se la rimozione è avvenuta con successo, false altrimenti
     * @throws SQLException se si verifica un errore di accesso al database
     */
    public boolean removeStop(User usr, String stopId) throws SQLException {
        return deleteData("stops", "stop_id", usr.getUsername(), stopId);
    }

    /**
     * Restituisce la lista delle fermate preferite dell'utente
     *
     * @param usr l'utente da cui recuperare le fermate
     * @return una lista di id delle fermate preferite
     * @throws SQLException se si verifica un errore di accesso al database
     */
    public List<String> getStops(User usr) throws SQLException {
        return loadData("stops", "stop_id", usr.getUsername());
    }

    /**
     * Aggiunge una linea preferita per l'utente specificato
     *
     * @param usr l'utente a cui associare la linea
     * @param routeId l'identificativo della linea
     * @return true se l'inserimento è avvenuto con successo,
     *         false altrimenti
     * @throws SQLException se si verifica un errore di accesso al database
     */
    public boolean addRoute(User usr, String routeId) throws SQLException {
        return saveData("routes", "route_id", usr.getUsername(), routeId);
    }

    /**
     * Restituisce la lista delle linee preferite dell'utente
     *
     * @param usr l'utente di cui recuperare le linee
     * @return una lista di identificativi delle linee preferite
     * @throws SQLException se si verifica un errore di accesso al database
     */
    public List<String> getRoutes(User usr) throws SQLException {
        return loadData("routes", "route_id", usr.getUsername());
    }

    /**
     * Rimuove una linea preferita associata all'utente
     *
     * @param usr l'utente associato alla linea
     * @param routeId l'id della linea da rimuovere
     * @return true se la rimozione è avvenuta con successo, false altrimenti
     * @throws SQLException se si verifica un errore di accesso al database
     */
    public boolean removeRoute(User usr, String routeId) throws SQLException {
        return deleteData("routes", "route_id", usr.getUsername(), routeId);
    }

    /**
     * Salva un dato nel database associandolo a un utente
     *
     * @param table il nome della tabella
     * @param column il nome della colonna
     * @param username il nome utente
     * @param id l'identificativo da salvare
     * @return true se salvataggio ha avuto successo
     * @throws SQLException se si verifica un errore di accesso al database
     */
    private boolean saveData(String table, String column, String username, String id)
            throws SQLException {

        String sql = "INSERT INTO " + table + "(username, " + column + ") VALUES(?,?)";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, id);
            int isExecuted = stmt.executeUpdate();
            return isExecuted > 0;
        }
    }

    /**
     * Carica dal database i dati delle preferenze utente
     * @param table il nome della tabella
     * @param column il nome della colonna da cui prendere i dati
     * @param username il nome utente
     * @return una lista di valori associati all'utente
     * @throws SQLException se si verifica un errore di accesso al database
     */
    private List<String> loadData(String table, String column, String username)
            throws SQLException {

        List<String> results = new ArrayList<>();
        String sql = "SELECT " + column + " FROM " + table + " WHERE username = ?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet resSet = stmt.executeQuery();
            while (resSet.next()) {
                results.add(resSet.getString(column));
            }
        }
        return results;
    }

    /**
     * Elimina un dato associato a un utente dal database
     *
     * @param table il nome della tabella
     * @param column il nome della colonna
     * @param username il nome utente
     * @param id l'id del valore da eliminare
     * @return true se l'eliminazione ha avuto successo
     * @throws SQLException se si verifica un errore di accesso al database
     */
    private boolean deleteData(String table, String column, String username, String id)
            throws SQLException {
        String sql = "DELETE FROM " + table + " WHERE username = ? AND " + column + " = ?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement stmt = c.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, id);
            int isExecuted = stmt.executeUpdate();
            return isExecuted > 0;
        }
    }
}
