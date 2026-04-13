package model;

public class DeluxeRoom extends Room {
    private static final long serialVersionUID = 1L;

    private String amenities;

    /**
     * DeluxeRoom.
     * 
     * @param roomId        The room ID
     * @param pricePerNight Base price per night
     * @param amenities     Comma-separated list of amenities
     */
    public DeluxeRoom(String roomId, double pricePerNight, String amenities) {
        super(roomId, RoomType.DELUXE, pricePerNight);
        this.amenities = amenities;
    }

    @Override
    public double calculatePrice(int nights) {
        return nights * getPricePerNight() * 1.20;
    }

    /**
     * @return The amenities offered in this deluxe room
     */
    public String getAmenities() {
        return amenities;
    }
}
