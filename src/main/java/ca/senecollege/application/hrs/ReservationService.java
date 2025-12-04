package ca.senecollege.application.hrs;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class ReservationService {

    private final JpaReservationRepository repo = new JpaReservationRepository();

    private final JpaReservationAddOnRepository addOnRepo = new JpaReservationAddOnRepository();

    public ReservationService() {
        seedDemoDataIfEmpty();
    }

    // -------------------------------------------------------------------------
    // CRUD
    // -------------------------------------------------------------------------

    public Reservation saveNewReservation(Reservation reservation) {
        return repo.save(reservation);
    }

    public Reservation updateReservation(Reservation reservation) {
        return repo.update(reservation);
    }

    public void deleteReservation(Long id) {
        repo.delete(id);
    }

    // Remove all add-ons attached to a reservation
    public void removeAddOns(Reservation reservation) {
        addOnRepo.deleteByReservation(reservation);
    }

    // -------------------------------------------------------------------------
    // Queries
    // -------------------------------------------------------------------------

    public List<Reservation> findAll() {
        return repo.findAll();
    }

    public Reservation findById(Long id) {
        return repo.findById(id);
    }

    public List<Reservation> search(String guestName, String phone,
                                    LocalDate from, LocalDate to,
                                    ReservationStatus status) {

        return repo.findAll().stream()
                .filter(r -> guestName == null || guestName.isBlank()
                        || r.getGuestName().toLowerCase().contains(guestName.toLowerCase()))
                .filter(r -> phone == null || phone.isBlank()
                        || r.getPhone().contains(phone))
                .filter(r -> status == null || r.getStatus() == status)
                .filter(r -> {
                    if (from == null && to == null) return true;
                    LocalDate ci = r.getCheckIn();
                    return (from == null || !ci.isBefore(from))
                            && (to == null || !ci.isAfter(to));
                })
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // Demo Data
    // -------------------------------------------------------------------------

    private void seedDemoDataIfEmpty() {
        if (!repo.findAll().isEmpty()) return;

        saveNewReservation(new Reservation(
                null,
                "John Doe",
                "416-555-1000",
                RoomType.SINGLE,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(3),
                ReservationStatus.BOOKED,
                420.00
        ));

        saveNewReservation(new Reservation(
                null,
                "Alice Smith",
                "647-555-2222",
                RoomType.DOUBLE,
                LocalDate.now().minusDays(2),
                LocalDate.now().plusDays(1),
                ReservationStatus.CHECKED_IN,
                780.50
        ));
    }

    // -------------------------------------------------------------------------
// Add-on Total for Final Billing
// -------------------------------------------------------------------------
    public double getAddOnTotal(Long reservationId) {
        Reservation reservation = repo.findById(reservationId);
        if (reservation == null) return 0.0;

        return addOnRepo.findByReservation(reservation)
                .stream()
                .mapToDouble(AddOn::getPrice)
                .sum();
    }

}
