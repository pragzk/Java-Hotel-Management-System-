package model;

/**
 * Defines the available types of rooms in the hotel.
 */
public enum RoomType {
    STANDARD, DELUXE, SUITE;

    /**
     * @return Capitalised string representation of the room type.
     */
    public String displayName() {
        String name = name();
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
    }
}
