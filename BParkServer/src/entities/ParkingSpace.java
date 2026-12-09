package entities;

/**
 * Represents a parking space in the system.
 * Each parking space has a unique ID and a status (e.g., "available", "occupied").
 */
public class ParkingSpace {

    // === Fields ===

    private int id;         // Unique identifier for the parking space
    private String status;  // Current status: e.g., "available" or "occupied"

    /**
     * Constructor to initialize a ParkingSpace object.
     *
     * @param id     Unique ID of the parking space
     * @param status Current status of the space
     */
    public ParkingSpace(int id, String status) {
        this.id = id;
        this.status = status;
    }

    /**
     * Gets the ID of the parking space.
     * 
     * @return ID of the parking space
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the current status of the parking space.
     *
     * @return Status string (e.g., "available", "occupied")
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets a new ID for the parking space.
     *
     * @param id New ID value
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Sets a new status for the parking space.
     *
     * @param status New status string
     */
    public void setStatus(String status) {
        this.status = status;
    }
}
