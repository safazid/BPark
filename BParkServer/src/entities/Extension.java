package entities;

import java.sql.Timestamp;

/**
 * Represents a parking extension record made by a subscriber.
 * <p>
 * This class stores details of an extension, including its ID, the subscriber,
 * the original parking event being extended, the extension timestamp, duration,
 * and the associated reservation.
 * </p>
 */
public class Extension {

    // === Fields ===
    private int extensionId;            /** Unique ID for this extension record*/
    private int subscriberCode;         /** Subscriber who requested the extension*/
    private int originalEventId;        /** ID of the original parking event being extended*/
    private Timestamp extensionTime;    /** Timestamp when the extension was made*/
    private int reservationId;          /** Associated reservation ID*/
    private int durationInMinutes;      /** Extension duration in minutes*/

    /**
     * Constructs a new Extension object with all fields initialized.
     *
     * @param extensionId        the unique ID of the extension
     * @param subscriberCode     the code of the subscriber requesting the extension
     * @param originalEventId    the ID of the original parking event
     * @param extensionTime      the timestamp when the extension was made
     * @param reservationId      the ID of the associated reservation
     * @param durationInMinutes  the duration of the extension in minutes
     */
    public Extension(int extensionId, int subscriberCode, int originalEventId,
                     Timestamp extensionTime, int reservationId, int durationInMinutes) {
        this.extensionId = extensionId;
        this.subscriberCode = subscriberCode;
        this.originalEventId = originalEventId;
        this.extensionTime = extensionTime;
        this.reservationId = reservationId;
        this.durationInMinutes = durationInMinutes;
    }

    // === Getters and Setters ===

    /**
     * Gets the unique extension ID.
     * @return the extension ID
     */
    public int getExtensionId() { return extensionId; }

    /**
     * Sets the reservation ID.
     * @param id the ID of the reservation
     */
    public void setExtensionId(int id) { this.extensionId = id; }

    /**
     * Gets the subscriber code associated with this extension.
     *
     * @return the subscriber code
     */
    public int getSubscriberCode() { return subscriberCode; }

    /**
     * Sets the subscriber code for this extension.
     *
     * @param code the subscriber code
     */
    public void setSubscriberCode(int code) { this.subscriberCode = code; }

    /**
     * Gets the ID of the original parking event being extended.
     *
     * @return the original event ID
     */
    public int getOriginalEventId() { return originalEventId; }

    /**
     * Sets the ID of the original parking event.
     *
     * @param id the original event ID
     */
    public void setOriginalEventId(int id) { this.originalEventId = id; }

    /**
     * Gets the timestamp of when the extension was made.
     *
     * @return the extension timestamp
     */
    public Timestamp getExtensionTime() { return extensionTime; }

    /**
     * Sets the timestamp of the extension.
     *
     * @param time the new extension time
     */
    public void setExtensionTime(Timestamp time) { this.extensionTime = time; }

    /**
     * Gets the ID of the reservation associated with this extension.
     *
     * @return the reservation ID
     */
    public int getReservationId() { return reservationId; }

    /**
     * Sets the reservation ID associated with this extension.
     *
     * @param reservationId the reservation ID
     */
    public void setReservationId(int reservationId) { this.reservationId = reservationId; }

    /**
     * Gets the duration of the extension in minutes.
     *
     * @return the extension duration in minutes
     */
    public int getDurationInMinutes() { return durationInMinutes; }

    /**
     * Sets the duration of the extension in minutes.
     *
     * @param durationInMinutes the new extension duration
     */
    public void setDurationInMinutes(int durationInMinutes) { this.durationInMinutes = durationInMinutes; }
}