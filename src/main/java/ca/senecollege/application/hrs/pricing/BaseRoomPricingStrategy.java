package ca.senecollege.application.hrs.pricing;

import ca.senecollege.application.hrs.Reservation;
import ca.senecollege.application.hrs.RoomType;

import java.time.temporal.ChronoUnit;

public class BaseRoomPricingStrategy implements PricingStrategy {

    @Override
    public double calculate(Reservation reservation) {
        RoomType type = reservation.getRoomType();
        long nights = ChronoUnit.DAYS.between(
                reservation.getCheckIn(),
                reservation.getCheckOut()
        );
        return type.getBasePricePerNight() * nights;
    }
}
