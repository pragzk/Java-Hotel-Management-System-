package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Serializable, immutable class representing a room booking.
 */
public class Booking implements Serializable {
    private static final long serialVersionUID = 2L;

    private String bookingId;
    private String customerId;
    private String customerName;
    private String roomId;
    private RoomType roomType;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;

    /**
     * Constructs a new Booking.
     * @param bookingId The booking ID
     * @param customerId The customer ID
     * @param customerName The customer name
     * @param roomId The room ID
     * @param roomType The room type
     * @param checkInDate The check-in date
     * @param checkOutDate The check-out date
     */
    public Booking(String bookingId, String customerId, String customerName, 
                   String roomId, RoomType roomType, LocalDate checkInDate, LocalDate checkOutDate) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.roomId = roomId;
        this.roomType = roomType;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
    }

    /** @return The booking ID */
    public String getBookingId() { return bookingId; }

    /** @return The customer ID */
    public String getCustomerId() { return customerId; }

    /** @return The customer name */
    public String getCustomerName() { return customerName; }

    /** @return The room ID */
    public String getRoomId() { return roomId; }

    /** @return The room type */
    public RoomType getRoomType() { return roomType; }

    /** @return The check-in date */
    public LocalDate getCheckInDate() { return checkInDate; }

    /** @return The check-out date */
    public LocalDate getCheckOutDate() { return checkOutDate; }

    /** @return The number of nights for the stay */
    public int getNights() {
        return (int) ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }
}
