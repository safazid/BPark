package entities;

/**
 * Represents a single record in the parking history of a subscriber.
 * Each record includes a date, event-specific info, and a type (e.g. delivery, retrieval, extension).
 */
public class ParkingHistory {

    // === Fields ===
    private String date;     // The date and time of the event (as string)
    private String info;     // Event-specific information (e.g., code or message)
    private String type;     // Type of the event (e.g., delivery, retrieval, extension, etc.)

    /**
     * Constructor to create a new ParkingHistory entry.
     *
     * @param date  Date of the event
     * @param info  Information related to the event
     * @param type  Type/category of the event
     */
    public ParkingHistory(String date, String info, String type) {
        this.date = date;
        this.info = info;
        this.type = type;
    }

    /**
     * @return The date this event occurred
     */
    public String getDate() {
        return date;
    }

    /**
     * @return A formatted string describing the vehicle or event,
     *         based on the event type (e.g., confirmation code, parking code, notification, etc.)
     */
    public String getVehicle() {
        switch (type.toLowerCase()) {
            case "approved":
            case "cancelled":
                return "Confirmation Code: " + info;
            case "delivery":
            case "retrieval":
                return "Parking Code: " + info;
            case "notification":
                return "🔔 " + info;
            case "extension":
                return "⏱️ Extension → " + info;
            case "late_exit":
                return "⚠️ Late Exit → " + info;
            default:
                return info; // Fallback if type is unrecognized
        }
    }

    /**
     * @return The type of the event, capitalized (e.g., "Delivery", "Extension")
     */
    public String getDuration() {
        return capitalize(type);
    }

    /**
     * Capitalizes the first letter of a string and lowercases the rest.
     *
     * @param s The string to format
     * @return Capitalized version of the string
     */
    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }
}