package service;

import model.Bill;
import model.RoomType;
import util.FileManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Service class handling all billing and revenue logic.
 */
public class BillingService {

    private ArrayList<Bill> bills;
    private int billCounter;
    private static final String FILE_PATH = "data/bills.lst";

    /**
     * Constructor initializes collections and loads data.
     */
    public BillingService() {
        bills = new ArrayList<>();
        billCounter = 1;
        loadBillsFromFile();
    }

    /**
     * Generates a new bill and saves it.
     * @param customerId The customer ID
     * @param customerName The customer name
     * @param roomId The room ID
     * @param roomType The room type
     * @param checkIn The check-in date
     * @param checkOut The check-out date
     * @param ratePerNight The calculated rate per night
     * @return The generated Bill
     */
    public Bill generateBill(String customerId, String customerName, String roomId, 
                             RoomType roomType, LocalDate checkIn, LocalDate checkOut, 
                             double ratePerNight) {
        String billId = String.format("BILL-%04d", billCounter++);
        int nights = (int) java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        
        Bill bill = new Bill(billId, customerId, customerName, roomId, roomType, 
                             checkIn, checkOut, nights, ratePerNight);
        bills.add(bill);
        saveBillsToFile();
        return bill;
    }

    /** @return List of all bills */
    public List<Bill> getAllBills() {
        return new ArrayList<>(bills);
    }

    /**
     * Filters bills by customer name or ID.
     * @param query Search query
     * @return List of matching bills
     */
    public List<Bill> getBillsByCustomer(String query) {
        List<Bill> results = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return getAllBills();
        }
        
        String lowerQuery = query.toLowerCase();
        Iterator<Bill> iterator = bills.iterator();
        while (iterator.hasNext()) {
            Bill b = iterator.next();
            if (b.getCustomerName().toLowerCase().contains(lowerQuery) || 
                b.getCustomerId().toLowerCase().contains(lowerQuery)) {
                results.add(b);
            }
        }
        return results;
    }

    /** @return Total revenue from all bills */
    public double getTotalRevenue() {
        double total = 0;
        for (Bill b : bills) {
            total += b.getTotalAmount();
        }
        return total;
    }

    /** @return Total number of generated bills */
    public int getTotalBillCount() {
        return bills.size();
    }

    private void saveBillsToFile() {
        FileManager.saveToFile(FILE_PATH, bills);
    }

    @SuppressWarnings("unchecked")
    private void loadBillsFromFile() {
        Object data = FileManager.loadFromFile(FILE_PATH);
        if (data instanceof ArrayList) {
            bills = (ArrayList<Bill>) data;
            // Update counter based on existing bills
            for (Bill b : bills) {
                try {
                    int num = Integer.parseInt(b.getBillId().replace("BILL-", ""));
                    if (num >= billCounter) billCounter = num + 1;
                } catch (NumberFormatException ignored) {}
            }
        }
    }
}
