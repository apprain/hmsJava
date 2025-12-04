package ca.senecollege.application.hrs.billing;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Simple JPA-style repository for Payment entities.
 * Mirrors your other JpaXRepository classes.
 */
public class JpaPaymentRepository {

    private final Map<Long, Payment> store = new HashMap<>();
    private final AtomicLong idGen = new AtomicLong(1);

    // ---------------------------------------------------------
    // SAVE
    // ---------------------------------------------------------
    public Payment save(Payment payment) {
        if (payment.getId() == null) {
            payment.setId(idGen.getAndIncrement());
        }
        store.put(payment.getId(), payment);
        return payment;
    }

    // ---------------------------------------------------------
    // GET ALL PAYMENTS FOR A RESERVATION
    // ---------------------------------------------------------
    public List<Payment> findByReservationId(Long reservationId) {
        return store.values().stream()
                .filter(p -> Objects.equals(p.getReservationId(), reservationId))
                .sorted(Comparator.comparing(Payment::getTimestamp))
                .collect(Collectors.toList());
    }

    // ---------------------------------------------------------
    // COMPUTE TOTAL PAID
    // ---------------------------------------------------------
    public double getTotalPaid(Long reservationId) {
        return findByReservationId(reservationId).stream()
                .mapToDouble(Payment::getAmount)
                .sum();
    }

    // ---------------------------------------------------------
    // DELETE PAYMENT
    // ---------------------------------------------------------
    public void delete(Long id) {
        store.remove(id);
    }

    // ---------------------------------------------------------
    // DELETE ALL PAYMENTS FOR RESERVATION (optional used later)
    // ---------------------------------------------------------
    public void deleteByReservation(Long reservationId) {
        List<Long> toRemove = store.values().stream()
                .filter(p -> Objects.equals(p.getReservationId(), reservationId))
                .map(Payment::getId)
                .toList();

        toRemove.forEach(store::remove);
    }
}
