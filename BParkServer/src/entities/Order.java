package entities;

import java.io.Serializable;
import java.sql.Date;

/**
 * Represents a parking order made by a subscriber.
 * Implements Serializable for object transfer between client and server.
 */
@SuppressWarnings("serial")
public class Order implements Serializable {

    // === Fields ===
	/**
	 * Unique order ID.
	 */
    private int orderId;  
    
    /** Assigned parking space ID*/
    private int parkingSpace;  
    
    /** Code of the subscriber who placed the order*/
    private int subscriberCode;
    
    /** Date for which the parking is reserved*/
    private Date orderDate;   
    
    /** Date when the order was placed*/
    private Date placingDate;  
    
    /** Status of the order (e.g., "pending", "approved", "cancelled")*/
    private String status;           

    /**
     * Full constructor to initialize an Order object.
     *
     * @param orderId        Unique order ID
     * @param parkingSpace   Parking space assigned
     * @param subscriberCode Subscriber's unique code
     * @param orderDate      Date of the parking reservation
     * @param placingDate    Date the order was placed
     * @param status         Current status of the order
     */
    public Order(int orderId, int parkingSpace, int subscriberCode, Date orderDate, Date placingDate, String status) {
        this.orderId = orderId;
        this.parkingSpace = parkingSpace;
        this.subscriberCode = subscriberCode;
        this.orderDate = orderDate;
        this.placingDate = placingDate;
        this.status = status;
    }

    // === Getters ===

    /** @return Order ID */
    public int getOrderId() {
        return orderId;
    }

    /** @return Assigned parking space */
    public int getParkingSpace() {
        return parkingSpace;
    }

    /** @return Subscriber code */
    public int getSubscriberCode() {
        return subscriberCode;
    }

    /** @return Date of the parking reservation */
    public Date getOrderDate() {
        return orderDate;
    }

    /** @return Date when the order was placed */
    public Date getPlacingDate() {
        return placingDate;
    }

    /** @return Status of the order */
    public String getStatus() {
        return status;
    }

    // === Setters ===

    /** @param parkingSpace New parking space to assign */
    public void setParkingSpace(int parkingSpace) {
        this.parkingSpace = parkingSpace;
    }

    /** @param orderDate New reservation date */
    public void setOrderDate(Date orderDate) {
        this.orderDate = orderDate;
    }

    /** @param status New status of the order */
    public void setStatus(String status) {
        this.status = status;
    }

    // === toString ===

    /**
     * @return Human-readable summary of the order
     */
    @Override
    public String toString() {
        return "Order #" + orderId + " | Parking: " + parkingSpace + " | Status: " + status + " | Date: " + orderDate;
    }
}
