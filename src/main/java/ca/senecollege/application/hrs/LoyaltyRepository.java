package ca.senecollege.application.hrs;

import java.util.List;

public interface LoyaltyRepository {

    Loyalty save(Loyalty loyalty);

    Loyalty findById(Long id);

    Loyalty findByPhone(String phone);

    List<Loyalty> getAll();

    void delete(Long id);
}
