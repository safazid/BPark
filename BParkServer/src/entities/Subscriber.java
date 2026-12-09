package entities;

/**
 * Represents a subscriber in the BPARK system.
 * Contains personal information and credentials.
 */
public class Subscriber {

    // === Fields ===

    private int subscriberCode;  // Unique code assigned to each subscriber
    private String username;     // Subscriber's chosen username
    private String phone;        // Subscriber's phone number
    private String email;        // Subscriber's email address
    private String password;     // Subscriber's password (for login)

    /**
     * Constructor to initialize a subscriber with all required fields.
     *
     * @param code      Unique subscriber code
     * @param username  Username used for login/display
     * @param password  Password for login
     * @param phone     Subscriber's phone number
     * @param email     Subscriber's email address
     */
    public Subscriber(int code, String username, String password, String phone, String email) {
        this.subscriberCode = code;
        this.username = username;
        this.password = password;
        this.phone = phone;
        this.email = email;
    }

    // === Getters and Setters ===

    /**
     * Gets the unique code of the subscriber.
     * @return the subscriber code
     */
    public int getSubscriberCode() {
        return subscriberCode;
    }

    /**
     * Sets the unique code of the subscriber.
     * @param code the new subscriber code
     */
    public void setSubscriberCode(int code) {
        this.subscriberCode = code;
    }

    /**
     * Gets the subscriber's username.
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the subscriber's username.
     * @param username the new username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gets the subscriber's phone number.
     * @return the phone number
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Sets the subscriber's phone number.
     * @param phone the new phone number
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * Gets the subscriber's email address.
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the subscriber's email address.
     * @param email the new email address
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Gets the subscriber's password.
     * @return the password
     */
    public String getPassword() {
        return password;
    }
    /**
     * Sets the subscriber's password.
     * @param password the new password
     */
    public void setPassword(String password) {
        this.password = password;
    }
}
