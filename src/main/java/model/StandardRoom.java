package model;

/**
 * Concrete class representing a standard room.
 */
public class StandardRoom extends Room {
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a StandardRoom.
     * @param roomId The room ID
     * @param pricePerNight Base price per night
     */
    public StandardRoom(String roomId, double pricePerNight) {
        super(roomId, RoomType.STANDARD, pricePerNight);
    }

    @Override
    public double calculatePrice(int nights) {
        return nights * getPricePerNight();
    }
}
