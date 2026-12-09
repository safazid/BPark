package entities;

/**
 * Represents a Manager entity in the BPARK system.
 * A Manager has access to reports and administrative controls.
 */
public class Manager {

    // === Fields ===
    private int id;              /** Unique ID of the manager*/
    private String username;     /** Username used for login*/
    private String password;     /** Password used for authentication*/

    /**
     * Constructor to initialize all fields of the Manager.
     *
     * @param id        Unique manager ID
     * @param username  Login username
     * @param password  Login password
     */
    public Manager(int id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }

    // === Getters and Setters ===

    /**
     * Gets the manager ID.
     *
     * @return the ID of the manager
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the manager ID.
     *
     * @param id the new manager ID
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the manager's username.
     *
     * @return the login username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the manager's username.
     *
     * @param username the new login username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gets the manager's password.
     *
     * @return the login password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the manager's password.
     *
     * @param password the new login password
     */
    public void setPassword(String password) {
        this.password = password;
    }
}
