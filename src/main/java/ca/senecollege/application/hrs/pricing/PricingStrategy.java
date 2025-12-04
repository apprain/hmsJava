package ca.senecollege.application.hrs.pricing;

import ca.senecollege.application.hrs.Reservation;

public interface PricingStrategy {
    double calculate(Reservation reservation);
}
