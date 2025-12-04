package ca.senecollege.application.hrs;

import java.util.Optional;
import java.util.List;

public class GuestService {

    private final JpaGuestRepository repo = new JpaGuestRepository();

    // Create new guest or return existing one based on phone
    public Guest createOrFindGuest(String name, String phone, String email, String address) {
        Optional<Guest> existing = findByPhone(phone);

        if (existing.isPresent()) {
            return existing.get();
        }

        Guest g = new Guest(name, phone, email, address);
        repo.save(g);
        return g;
    }

    public Optional<Guest> findByPhone(String phone) {
        return repo.findByPhone(phone);
    }

    public List<Guest> findAll() {
        return repo.findAll();
    }

    public Guest update(Guest g) {
        return repo.update(g);
    }
}
