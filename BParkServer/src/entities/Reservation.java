package entities;

import java.sql.*;
import java.time.LocalDateTime;

/**
 * Represents a reservation made by a subscriber.
 * Includes reservation time, approval code, and status.
 */
public class Reservation {

    // === Fields ===

    private int reservationId;              /** Unique reservation ID*/
    private int subscriberCode;             /** Code identifying the subscriber*/
    private Timestamp reservationDatetime;  /** Scheduled datetime for the reservation*/
    private String approvalCode;            /** Approval code sent to the user*/
    private String status;                  /** Current status (e.g., "pending", "approved", "cancelled")*/

    /**
     * Constructs a new {@code Reservation} object with all its fields.
     *
     * @param reservationId        Unique reservation ID
     * @param subscriberCode       Subscriber's unique code
     * @param reservationDatetime  Timestamp representing the scheduled reservation time
     * @param approvalCode         Unique approval code for the reservation
     * @param status               Current status of the reservation (e.g., pending, approved)
     */
    public Reservation(int reservationId, int subscriberCode,
                       Timestamp reservationDatetime, String approvalCode, String status) {
        this.reservationId = reservationId;
        this.subscriberCode = subscriberCode;
        this.reservationDatetime = reservationDatetime;
        this.approvalCode = approvalCode;
        this.status = status;
    }

    // === Getters and Setters ===
    /**
     * @return the unique reservation ID
     */
    public int getReservationId() { return reservationId; }
   
    /**
     * @param reservationId the reservation ID to set
     */
    public void setReservationId(int reservationId) { this.reservationId = reservationId; }

    /**
     * @return the subscriber's unique code
     */
    public int getSubscriberCode() { return subscriberCode; }
   
    /**
     * @param subscriberCode the subscriber code to set
     */ 
    public void setSubscriberCode(int subscriberCode) { this.subscriberCode = subscriberCode; }

    /**
     * @return the reservation date and time
     */
    public Timestamp getReservationDatetime() { return reservationDatetime; }
   
    /**
     * @param reservationDatetime the reservation timestamp to set
     */
    public void setReservationDatetime(Timestamp reservationDatetime) {
        this.reservationDatetime = reservationDatetime;
    }

    /**
     * @return the approval code associated with the reservation
     */
    public String getApprovalCode() { return approvalCode; }
   
    /**
     * @param approvalCode the approval code to set
     */
    public void setApprovalCode(String approvalCode) { this.approvalCode = approvalCode; }

    /**
     * @return the current status of the reservation
     */
    public String getStatus() { return status; }
   
    /**
     * @param status the reservation status to set
     */
    public void setStatus(String status) { this.status = status; }

    /**
     * Returns how many times the reservation was extended.
     *
     * @param conn the SQL connection used to query the database
     * @return the number of extensions found in the 'extensions' table for this reservation
     */
    public int getExtensionCount(Connection conn) {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM extensions WHERE original_event_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, reservationId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Log any SQL errors
        }
        return count;
    }

    /**
     * Calculates the expected end time of the reservation including all extensions.
     * <p>Each extension adds 4 hours to the reservation duration.</p>
     *
     * @param conn the SQL connection used to get the extension count
     * @return a {@code Timestamp} representing the theoretical end time
     */
    public Timestamp getEndTime(Connection conn) {
        int extensionCount = getExtensionCount(conn);
        LocalDateTime start = reservationDatetime.toLocalDateTime();
        LocalDateTime end = start.plusHours(4L * (1 + extensionCount)); // Each reservation = 4 hours block
        return Timestamp.valueOf(end);
    }

    /**
     * Checks whether the reservation has been extended.
     *
     * @param conn the SQL connection used to check for extensions
     * @return {@code true} if one or more extensions exist, {@code false} otherwise
     */
    public boolean hasExtension(Connection conn) {
        return getExtensionCount(conn) > 0;
    }
}
