package ca.senecollege.application.hrs;

/**
 * Simple add-on service types with a flat price per reservation.
 */
public enum AddOnType {
    WIFI("Wi-Fi", 10.0),
    BREAKFAST("Breakfast", 15.0),
    PARKING("Parking", 20.0),
    SPA("Spa Access", 30.0);

    private final String label;
    private final double price;

    AddOnType(String label, double price) {
        this.label = label;
        this.price = price;
    }

    public String getLabel() {
        return label;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return label + String.format(" (+$%.2f)", price);
    }
}