package ca.senecollege.application.hrs;

/**
 * Reservation lifecycle states used by both Kiosk and Admin.
 */
public enum ReservationStatus {

    /** Guest has booked but has not yet arrived */
    BOOKED,

    /** Guest has been checked-in by admin */
    CHECKED_IN,

    /** Guest has completed stay and checked-out */
    CHECKED_OUT,

    /** Reservation was cancelled by admin or kiosk timeout */
    CANCELLED,

    /** Payment is pending (optional for admin billing workflow) */
    PENDING_PAYMENT,

    /** Payment has been collected */
    PAID;

    @Override
    public String toString() {
        // Display-friendly formatting
        return switch (this) {
            case BOOKED -> "Booked";
            case CHECKED_IN -> "Checked-In";
            case CHECKED_OUT -> "Checked-Out";
            case CANCELLED -> "Cancelled";
            case PENDING_PAYMENT -> "Pending Payment";
            case PAID -> "Paid";
        };
    }
}
