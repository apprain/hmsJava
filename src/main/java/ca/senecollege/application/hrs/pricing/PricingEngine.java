package ca.senecollege.application.hrs.pricing;

import ca.senecollege.application.hrs.Loyalty;
import ca.senecollege.application.hrs.Reservation;

import java.util.ArrayList;
import java.util.List;

public class PricingEngine {

    private final List<PricingStrategy> strategies = new ArrayList<>();

    public PricingEngine(Reservation reservation, Loyalty loyalty) {
        strategies.add(new BaseRoomPricingStrategy());
        strategies.add(new WeekendPricingStrategy());
        strategies.add(new SeasonalPricingStrategy());
        strategies.add(new LoyaltyDiscountStrategy(loyalty));
        // Add-ons are NOT here (handled by Decorator)
    }

    public double computeTotal(Reservation r) {
        return strategies.stream()
                .mapToDouble(s -> s.calculate(r))
                .sum();
    }
}
