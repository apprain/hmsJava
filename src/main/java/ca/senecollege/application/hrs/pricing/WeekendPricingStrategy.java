package ca.senecollege.application.hrs.pricing;

import ca.senecollege.application.hrs.Reservation;

import java.time.DayOfWeek;
import java.time.LocalDate;

public class WeekendPricingStrategy implements PricingStrategy {

    @Override
    public double calculate(Reservation reservation) {
        double extra = 0;
        LocalDate date = reservation.getCheckIn();

        while (date.isBefore(reservation.getCheckOut())) {
            DayOfWeek day = date.getDayOfWeek();
            if (day == DayOfWeek.FRIDAY || day == DayOfWeek.SATURDAY) {
                extra += 20.0;  // weekend surcharge
            }
            date = date.plusDays(1);
        }
        return extra;
    }
}
