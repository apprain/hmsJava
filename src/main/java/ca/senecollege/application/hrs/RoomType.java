package ca.senecollege.application.hrs;

/**
 * Supported room types for Reza Inns.
 */
public enum RoomType {
    SINGLE("Single", 120.0, 2),
    DOUBLE("Double", 180.0, 4),
    DELUXE("Deluxe", 240.0, 2),
    PENTHOUSE("Penthouse", 400.0, 2);

    private final String label;
    private final double basePricePerNight;
    private final int maxOccupancy;

    RoomType(String label, double basePricePerNight, int maxOccupancy) {
        this.label = label;
        this.basePricePerNight = basePricePerNight;
        this.maxOccupancy = maxOccupancy;
    }

    public String getLabel() {
        return label;
    }

    public double getBasePricePerNight() {
        return basePricePerNight;
    }

    public int getMaxOccupancy() {
        return maxOccupancy;
    }

    @Override
    public String toString() {
        return label;
    }

    public static RoomType fromLabel(String label) {
        for (RoomType r : values()) {
            if (r.getLabel().equalsIgnoreCase(label)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Unknown room type: " + label);
    }

}