package model;

import java.io.Serializable;

public abstract class Room implements Serializable, Comparable<Room> {
    private static final long serialVersionUID = 1L;

    private String roomId;
    private RoomType roomType;
    private double pricePerNight;
    private boolean available;

    /**
     * Base constructor for a Room.
     * 
     * @param roomId        The room ID
     * @param roomType      The type of the room
     * @param pricePerNight The base price per night
     */
    protected Room(String roomId, RoomType roomType, double pricePerNight) {
        this.roomId = roomId;
        this.roomType = roomType;
        this.pricePerNight = pricePerNight;
        this.available = true;
    }

    /**
     * Calculates the total price for a given number of nights.
     * 
     * @param nights The number of nights to calculate the price for
     * @return The calculated total price
     */
    public abstract double calculatePrice(int nights);

    /**
     * @return The room ID
     */
    public String getRoomId() {
        return roomId;
    }

    /**
     * @return The type of the room
     */
    public RoomType getRoomType() {
        return roomType;
    }

    /**
     * @return The base price per night
     */
    public double getPricePerNight() {
        return pricePerNight;
    }

    /**
     * @return True if the room is available, false otherwise
     */
    public boolean isAvailable() {
        return available;
    }

    /**
     * Sets the availability status of the room.
     * 
     * @param available Available status
     */
    public void setAvailable(boolean available) {
        this.available = available;
    }

    /**
     * @return The string representation of the availability status
     */
    public String getAvailabilityStatus() {
        return available ? "Available" : "Booked";
    }

    @Override
    public int compareTo(Room other) {
        return this.roomId.compareTo(other.roomId);
    }

    @Override
    public String toString() {
        return roomId + " | " + roomType.displayName() + " | Rs." + pricePerNight;
    }
}
