package service;

import model.Bill;
import model.Booking;
import model.DeluxeRoom;
import model.Room;
import model.StandardRoom;
import util.FileManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/**
 * Core service class for managing rooms and bookings.
 */
public class HotelService {

    private ArrayList<Room> rooms;
    private ArrayList<Booking> bookings;
    private HashMap<String, Booking> roomBookingMap;
    private int bookingCounter;
    private BillingService billingService;

    private static final String ROOMS_FILE = "data/rooms.lst";
    private static final String BOOKINGS_FILE = "data/bookings.lst";

    /**
     * Initializes the service, collections, and loads data.
     * @param billingService Reference to the billing service
     */
    public HotelService(BillingService billingService) {
        this.rooms = new ArrayList<>();
        this.bookings = new ArrayList<>();
        this.roomBookingMap = new HashMap<>();
        this.bookingCounter = 1;
        this.billingService = billingService;

        loadRoomsFromFile();
        loadBookingsFromFile();

        if (rooms.isEmpty()) {
            loadSampleData();
        }
    }

    /**
     * Adds a new room to the system.
     * @param room The room to add
     * @throws IllegalArgumentException if room with same ID already exists
     */
    public void addRoom(Room room) {
        for (Room r : rooms) {
            if (r.getRoomId().equalsIgnoreCase(room.getRoomId())) {
                throw new IllegalArgumentException("Room internally exists with ID: " + room.getRoomId());
            }
        }
        rooms.add(room);
        saveRoomsToFile();
    }

    /**
     * @return Sorted list of all rooms
     */
    public List<Room> getAllRooms() {
        Collections.sort(rooms);
        return new ArrayList<>(rooms);
    }

    /**
     * @return List of strings representing available rooms
     */
    public List<String> getAvailableRoomList() {
        List<String> available = new ArrayList<>();
        Iterator<Room> iterator = rooms.iterator();
        while (iterator.hasNext()) {
            Room r = iterator.next();
            if (r.isAvailable()) {
                available.add(r.toString());
            }
        }
        return available;
    }
    
    /**
     * Gets a Room object by its ID.
     * @param roomId The target room ID
     * @return The Room object, or null if not found
     */
    public Room getRoomById(String roomId) {
        for (Room r : rooms) {
            if (r.getRoomId().equals(roomId)) {
                return r;
            }
        }
        return null;
    }

    /**
     * Books a room.
     * @param customerName The customer's name
     * @param customerId The customer's ID
     * @param roomDisplay The composite display string of the selected room
     * @param checkIn Check-in date
     * @param checkOut Check-out date
     * @return The created Booking object
     */
    public Booking bookRoom(String customerName, String customerId, String roomDisplay, 
                            LocalDate checkIn, LocalDate checkOut) {
        String roomId = roomDisplay.split("\\|")[0].trim();
        Room targetRoom = null;

        for (Room r : rooms) {
            if (r.getRoomId().equals(roomId)) {
                targetRoom = r;
                break;
            }
        }

        if (targetRoom == null) {
            throw new IllegalArgumentException("Room not found: " + roomId);
        }
        
        if (!targetRoom.isAvailable() || roomBookingMap.containsKey(roomId)) {
            throw new IllegalArgumentException("Room is already booked.");
        }

        String bookingId = String.format("BK-%04d", bookingCounter++);
        Booking booking = new Booking(bookingId, customerId, customerName, roomId, 
                                      targetRoom.getRoomType(), checkIn, checkOut);
        
        targetRoom.setAvailable(false);
        bookings.add(booking);
        roomBookingMap.put(roomId, booking);
        
        saveBookingsToFile();
        saveRoomsToFile();
        
        return booking;
    }

    /**
     * Processes a checkout.
     * @param bookingId The ID of the booking to checkout
     * @return The generated Bill
     */
    public Bill checkoutRoom(String bookingId) {
        Iterator<Booking> iterator = bookings.iterator();
        while (iterator.hasNext()) {
            Booking b = iterator.next();
            if (b.getBookingId().equals(bookingId)) {
                Room room = getRoomById(b.getRoomId());
                if (room != null) {
                    room.setAvailable(true);
                }
                
                roomBookingMap.remove(b.getRoomId());
                iterator.remove(); // Safe removal pattern
                
                // Polymorphic calculation done inside generateBill call conceptually:
                // Actually, Bill needs ratePerNight. We get it from the base price.
                // The actual total equals room.calculatePrice(nights), so derived ratePerNight = price / nights.
                double actualTotal = 0;
                if (room != null) {
                   actualTotal = room.calculatePrice(b.getNights());
                }
                double ratePerNight = b.getNights() > 0 ? actualTotal / b.getNights() : 0;
                
                Bill bill = billingService.generateBill(b.getCustomerId(), b.getCustomerName(), 
                           b.getRoomId(), b.getRoomType(), b.getCheckInDate(), 
                           b.getCheckOutDate(), ratePerNight);
                
                saveBookingsToFile();
                saveRoomsToFile();
                return bill;
            }
        }
        throw new IllegalArgumentException("Booking not found: " + bookingId);
    }

    /** @return All current active bookings */
    public List<Booking> getAllBookings() {
        return new ArrayList<>(bookings);
    }

    /** @return Total number of rooms */
    public int getTotalRooms() {
        return rooms.size();
    }

    /** @return Number of available rooms */
    public int getAvailableCount() {
        int count = 0;
        for (Room r : rooms) {
            if (r.isAvailable()) count++;
        }
        return count;
    }

    /** @return Number of booked rooms */
    public int getBookedCount() {
        return getTotalRooms() - getAvailableCount();
    }

    private void saveRoomsToFile() {
        FileManager.saveToFile(ROOMS_FILE, rooms);
    }

    @SuppressWarnings("unchecked")
    private void loadRoomsFromFile() {
        Object data = FileManager.loadFromFile(ROOMS_FILE);
        if (data instanceof ArrayList) {
            rooms = (ArrayList<Room>) data;
        }
    }

    private void saveBookingsToFile() {
        FileManager.saveToFile(BOOKINGS_FILE, bookings);
    }

    @SuppressWarnings("unchecked")
    private void loadBookingsFromFile() {
        Object data = FileManager.loadFromFile(BOOKINGS_FILE);
        if (data instanceof ArrayList) {
            bookings = (ArrayList<Booking>) data;
            
            // Rebuild map and counter
            for (Booking b : bookings) {
                roomBookingMap.put(b.getRoomId(), b);
                try {
                    int num = Integer.parseInt(b.getBookingId().replace("BK-", ""));
                    if (num >= bookingCounter) bookingCounter = num + 1;
                } catch (NumberFormatException ignored) {}
            }
        }
    }

    private void loadSampleData() {
        rooms.add(new StandardRoom("R-101", 1200));
        rooms.add(new StandardRoom("R-201", 1400));
        rooms.add(new DeluxeRoom("R-301", 2500, "AC, WiFi, Jacuzzi"));
        rooms.add(new DeluxeRoom("R-302", 3000, "AC, WiFi, Sea view"));
        rooms.add(new StandardRoom("R-102", 1600));
        saveRoomsToFile();
    }
}
