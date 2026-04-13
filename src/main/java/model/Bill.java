package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Serializable class representing a customer bill with auto-calculated 18% GST.
 */
public class Bill implements Serializable {
    private static final long serialVersionUID = 4L;
    public static final double TAX_RATE = 0.18;

    private String billId;
    private String customerId;
    private String customerName;
    private String roomId;
    private RoomType roomType;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private int nights;
    private double ratePerNight;
    private double subtotal;
    private double taxAmount;
    private double totalAmount;
    private LocalDate billDate;

    /**
     * Constructs a Bill and auto-calculates derived financial fields.
     */
    public Bill(String billId, String customerId, String customerName, String roomId, 
                RoomType roomType, LocalDate checkInDate, LocalDate checkOutDate, 
                int nights, double ratePerNight) {
        this.billId = billId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.roomId = roomId;
        this.roomType = roomType;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.nights = nights;
        this.ratePerNight = ratePerNight;
        this.subtotal = nights * ratePerNight;
        this.taxAmount = this.subtotal * TAX_RATE;
        this.totalAmount = this.subtotal + this.taxAmount;
        this.billDate = LocalDate.now();
    }

    /** @return Generated multi-line invoice string. */
    public String generateInvoice() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        return String.format(
            "══════════════════════════════════════\n" +
            "         HOTEL MANAGEMENT SYSTEM\n" +
            "                INVOICE\n" +
            "══════════════════════════════════════\n" +
            "Bill ID      : %s\n" +
            "Bill Date    : %s\n" +
            "──────────────────────────────────────\n" +
            "Guest Name   : %s\n" +
            "Customer ID  : %s\n" +
            "──────────────────────────────────────\n" +
            "Room         : %s (%s)\n" +
            "Check-in     : %s\n" +
            "Check-out    : %s\n" +
            "Duration     : %d night(s)\n" +
            "Rate/Night   : Rs. %.2f\n" +
            "──────────────────────────────────────\n" +
            "Subtotal     : Rs. %.2f\n" +
            "GST (18%%)    : Rs. %.2f\n" +
            "══════════════════════════════════════\n" +
            "TOTAL        : Rs. %.2f\n" +
            "══════════════════════════════════════\n" +
            "  Thank you for staying with us!\n",
            billId, billDate.format(fmt), customerName, customerId, roomId, 
            roomType.displayName(), checkInDate.format(fmt), checkOutDate.format(fmt), 
            nights, ratePerNight, subtotal, taxAmount, totalAmount
        );
    }

    public String getBillId() { return billId; }
    public String getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getRoomId() { return roomId; }
    public RoomType getRoomType() { return roomType; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public int getNights() { return nights; }
    public double getRatePerNight() { return ratePerNight; }
    public double getSubtotal() { return subtotal; }
    public double getTaxAmount() { return taxAmount; }
    public double getTotalAmount() { return totalAmount; }
    public LocalDate getBillDate() { return billDate; }
}
