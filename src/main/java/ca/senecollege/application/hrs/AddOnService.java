package ca.senecollege.application.hrs;

import java.util.List;

public class AddOnService {

    private final JpaReservationAddOnRepository addOnRepo = new JpaReservationAddOnRepository();

    // Create and persist a new AddOn for a reservation
    public AddOn addAddOnToReservation(Reservation reservation, AddOnType type) {
        AddOn addOn = new AddOn();
        addOn.setReservation(reservation);
        addOn.setType(type);
        addOn.setPrice(type.getPrice());

        return addOnRepo.save(addOn);
    }

    // Get all add-ons attached to a reservation
    public List<AddOn> getAddOnsForReservation(Reservation reservation) {
        return addOnRepo.findByReservation(reservation);
    }

    // Clear all add-ons for a reservation using bulk delete
    public void clearReservationAddOns(Reservation reservation) {
        addOnRepo.deleteByReservation(reservation);
    }
}
