package ca.senecollege.application.hrs;

import java.util.List;

public interface AddOnRepository {

    AddOn save(AddOn addOn);

    List<AddOn> findByReservation(Reservation reservation);


}
