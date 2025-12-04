package ca.senecollege.application.hrs;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository {

    List<Reservation> findAll();

    Optional<Reservation> findById(Long id);

    List<Reservation> search(String guestName,
                             String phone,
                             LocalDate from,
                             LocalDate to,
                             ReservationStatus status);

    Reservation save(Reservation reservation);

    void delete(Reservation reservation);
}
