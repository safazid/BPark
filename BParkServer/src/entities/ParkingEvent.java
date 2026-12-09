package entities;

import java.sql.Timestamp;

/**
 * Represents a single event related to parking activity in the BPARK system.
 * <p>
 * Each event corresponds to a specific action involving a subscriber and a parking session,
 * such as:
 * <ul>
 *     <li><b>delivery</b> — when a car enters the parking lot</li>
 *     <li><b>retrieval</b> — when a car exits</li>
 *     <li><b>extension</b> — when parking time is extended</li>
 *     <li><b>late_exit</b> — when a vehicle is retrieved after the allowed time</li>
 * </ul>
 * 
 *
 * <p>This class is used to store and display all historical parking activity logs
 * in the system, including time, type, and subscriber information.</p>
 */
public class ParkingEvent {

    // === Fields ===
	
    /** Unique ID of the parking event (primary key). */
    private int eventId;   
    
    /** The parking code associated with the parking session (e.g., "PC123456"). */
    private String parkingCode;    
    
    /** Code of the subscriber who performed this event (foreign key). */
    private int subscriberCode;     
    
    /** The type of event (e.g., "delivery", "retrieval", "extension", "late_exit"). */
    private String eventType; 
    
    /** The timestamp when the event was recorded (i.e., event creation time). */
    private Timestamp eventTime; 
    
    /** Optional: The end time of the event, used in cases like retrieval or extension. */
    private Timestamp endTime;
    
    /** Notes or additional remarks related to the event (e.g., "retrieved on time"). */
    private String notes;            
   
    /** The ID of the parking spot used during the event (optional in some cases). */
    private int spotId;  

    /**
     * Full constructor to initialize a {@code ParkingEvent} without setting {@code spotId}.
     * (Use {@link #setSpotId(int)} separately if needed.)
     *
     * @param eventId        the unique ID of the event
     * @param parkingCode    the associated parking code
     * @param subscriberCode the subscriber involved in the event
     * @param eventType      the type of the event (e.g., delivery, retrieval)
     * @param eventTime      the timestamp when the event occurred
     * @param endTime        the time the event ended (nullable)
     * @param notes          optional notes or details
     */
    public ParkingEvent(int eventId, String parkingCode, int subscriberCode, String eventType,
                        Timestamp eventTime, Timestamp endTime, String notes) {
        this.eventId = eventId;
        this.parkingCode = parkingCode;
        this.subscriberCode = subscriberCode;
        this.eventType = eventType;
        this.eventTime = eventTime;
        this.endTime = endTime;
        this.notes = notes;
    }

    // === Getters ===

    /** @return The unique event ID */
    public int getEventId() { return eventId; }

    /** @return The parking code associated with this event */
    public String getParkingCode() { return parkingCode; }

    /** @return The subscriber code involved in the event */
    public int getSubscriberCode() { return subscriberCode; }

    /** @return Type of the event (e.g. "delivery", "retrieval") */
    public String getEventType() { return eventType; }

    /** @return Start time of the event */
    public Timestamp getEventTime() { return eventTime; }

    /** @return End time of the event (can be null) */
    public Timestamp getEndTime() { return endTime; }

    /** @return Additional notes or remarks about the event */
    public String getNotes() { return notes; }

    /** @return the parking spot ID associated with this event */
    public int getSpotId() { return spotId;}
    // === Setters ===

    /** @param eventId Set the unique event ID */
    public void setEventId(int eventId) { this.eventId = eventId; }

    /** @param parkingCode Set the parking code */
    public void setParkingCode(String parkingCode) { this.parkingCode = parkingCode; }

    /** @param subscriberCode Set the subscriber code */
    public void setSubscriberCode(int subscriberCode) { this.subscriberCode = subscriberCode; }

    /** @param eventType Set the type of the event */
    public void setEventType(String eventType) { this.eventType = eventType; }

    /** @param eventTime Set the start time of the event */
    public void setEventTime(Timestamp eventTime) { this.eventTime = eventTime; }

    /** @param endTime Set the end time of the event */
    public void setEndTime(Timestamp endTime) { this.endTime = endTime; }

    /** @param notes Set any remarks or notes about the event */
    public void setNotes(String notes) { this.notes = notes; }
    
    /** @param spotId set the parking spot ID used in this event */
    public void setSpotId(int spotId) { this.spotId = spotId; }
}
