package ca.senecollege.application.hrs;

/**
 * Simple hard-coded room model (no DB).
 * Price and occupancy come from RoomType.
 */
public class Room {

    private final int roomNumber;
    private final RoomType roomType;

    public Room(int roomNumber, RoomType roomType) {
        this.roomNumber = roomNumber;
        this.roomType = roomType;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public int getOccupancy() {
        return roomType.getMaxOccupancy();
    }

    public double getPricePerNight() {
        return roomType.getBasePricePerNight();
    }

    public String getTypeLabel() {
        return roomType.getLabel();
    }
}
