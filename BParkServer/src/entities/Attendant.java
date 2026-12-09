package entities; // Declares that this class is part of the 'entities' package

/**
 * Represents an Attendant (e.g., parking lot worker) with an ID, username, and password.
 */
public class Attendant {

    // === Fields ===
    private int id;              // Unique identifier for the attendant
    private String username;     // Login username for the attendant
    private String password;     // Login password for the attendant

    /**
     * Constructor to initialize all fields of an Attendant.
     *
     * @param id        Attendant's ID
     * @param username  Attendant's username
     * @param password  Attendant's password
     */
    public Attendant(int id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }

    // === Getters and Setters ===

    /**
     * Gets the attendant's ID.
     * @return id
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the attendant's ID.
     * @param id new ID
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the attendant's username.
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the attendant's username.
     * @param username new username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gets the attendant's password.
     * @return password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the attendant's password.
     * @param password new password
     */
    public void setPassword(String password) {
        this.password = password;
    }
}
