package entities;

import java.sql.Timestamp;

/**
 * Represents a notification sent to a subscriber in the BPARK system.
 * Each notification contains a message and a timestamp indicating when it was sent.
 */
public class Notification {

    // === Fields ===
    private int notificationId;       // Unique ID for the notification
    private int subscriberCode;       // The code of the subscriber who received the notification
    private String message;           // The content of the notification
    private Timestamp sentTime;       // The timestamp when the notification was sent

    /**
     * Constructor to initialize all fields of the Notification.
     *
     * @param notificationId  Unique identifier of the notification
     * @param subscriberCode  Code of the subscriber receiving the message
     * @param message         Content of the notification
     * @param sentTime        Time when the notification was sent
     */
    public Notification(int notificationId, int subscriberCode, String message, Timestamp sentTime) {
        this.notificationId = notificationId;
        this.subscriberCode = subscriberCode;
        this.message = message;
        this.sentTime = sentTime;
    }

    // === Getters and Setters ===

    /**
     * Gets the notification ID.
     * @return notificationId
     */
    public int getNotificationId() {
        return notificationId;
    }

    /**
     * Sets the notification ID.
     * @param id new notification ID
     */
    public void setNotificationId(int id) {
        this.notificationId = id;
    }

    /**
     * Gets the subscriber code.
     * @return subscriberCode
     */
    public int getSubscriberCode() {
        return subscriberCode;
    }

    /**
     * Sets the subscriber code.
     * @param code new subscriber code
     */
    public void setSubscriberCode(int code) {
        this.subscriberCode = code;
    }

    /**
     * Gets the message content of the notification.
     * @return message text
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the message content of the notification.
     * @param message new message content
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Gets the time when the notification was sent.
     * @return sentTime as Timestamp
     */
    public Timestamp getSentTime() {
        return sentTime;
    }

    /**
     * Sets the sent time of the notification.
     * @param time new sent time
     */
    public void setSentTime(Timestamp time) {
        this.sentTime = time;
    }
}
