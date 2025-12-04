package ca.senecollege.application.hrs;

import java.util.List;

public class LoyaltyService {

    private final LoyaltyRepository repository;

    public LoyaltyService(LoyaltyRepository repository) {
        this.repository = repository;
    }

    // Create or load loyalty account
    public Loyalty getOrCreate(String guestName, String phone) {
        Loyalty existing = repository.findByPhone(phone);
        if (existing != null) return existing;

        Loyalty newAcc = new Loyalty(guestName, phone);
        System.out.println("++++++++++++++++++++ " );
        return repository.save(newAcc);
    }

    // Earn points based on reservation total
    public void earnPoints(String name,String phone, double amount) {
        int points = (int) (amount / 10); // Example: $10 = 1 point
        System.out.println("Earning here ++++++++++++++++++++ " + points);
        Loyalty acc = getOrCreate(name, phone);
        acc.addPoints(points);
        repository.save(acc);
    }



    // Add points (used after successful booking/payment)
    public Loyalty addPoints(String phone, int points) {
        Loyalty loyalty = repository.findByPhone(phone);
        if (loyalty == null) return null;

        loyalty.addPoints(points);
        return repository.save(loyalty);
    }

    // Redeem points
    public boolean redeemPoints(String phone, int points) {
        Loyalty loyalty = repository.findByPhone(phone);
        if (loyalty == null) return false;

        boolean ok = loyalty.redeemPoints(points);
        repository.save(loyalty);
        return ok;
    }

    public List<Loyalty> listAll() {
        return repository.getAll();
    }

    public Loyalty findByPhone(String phone) {
        return repository.findByPhone(phone);
    }
}
