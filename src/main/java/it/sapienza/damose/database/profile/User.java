package it.sapienza.damose.database.profile;

/**
 * classe rappresentante l'utente
 */
public class User {
    private String username;
    private int id;
    /**
     * @param id  id utenza
     * @param username -> nome utente
     */
    public User(int id, String username) {
        this.id = id;
        this.username = username;
    }
    /**
     * @return ritorna il nome utente
     */
    public String getUsername() {return username;}
    /**
     * @return ritorna l'id dell'utente
     */
	public int getId() {return id;}
}