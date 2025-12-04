package ca.senecollege.application.hrs.pricing;

import ca.senecollege.application.hrs.Loyalty;
import ca.senecollege.application.hrs.Reservation;

public class LoyaltyDiscountStrategy implements PricingStrategy {

    private final Loyalty account;

    public LoyaltyDiscountStrategy(Loyalty account) {
        this.account = account;
    }

    @Override
    public double calculate(Reservation reservation) {
        if (account.getTotalPoints() >= 100) {
            return -20.0;  // flat $20 discount
        }
        return 0;
    }
}
