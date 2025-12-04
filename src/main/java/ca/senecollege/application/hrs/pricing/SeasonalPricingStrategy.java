package ca.senecollege.application.hrs.pricing;

import ca.senecollege.application.hrs.Reservation;

import java.time.LocalDate;

public class SeasonalPricingStrategy implements PricingStrategy {

    @Override
    public double calculate(Reservation reservation) {
        double extra = 0;

        LocalDate date = reservation.getCheckIn();
        while (date.isBefore(reservation.getCheckOut())) {
            int month = date.getMonthValue();
            if (month >= 6 && month <= 8) {
                extra += 15.0;  // summer surcharge
            }
            date = date.plusDays(1);
        }
        return extra;
    }
}
