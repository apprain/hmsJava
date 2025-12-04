package ca.senecollege.application.hrs;

import ca.senecollege.application.hrs.billing.*;
import ca.senecollege.application.hrs.observers.AvailabilityPublisher;
import ca.senecollege.application.hrs.pricing.*;

import java.time.LocalDate;
import java.util.List;

public class BookingService {

    private final GuestService guestService = new GuestService();
    private final AddOnService addOnService = new AddOnService();
    private final LoyaltyRepository loyaltyRepository = new JpaLoyaltyRepository();
    private final LoyaltyService loyaltyService = new LoyaltyService(loyaltyRepository);
    private final PaymentService paymentService = new PaymentService();
    private final ReservationService reservationService = new ReservationService();

    private final AvailabilityPublisher availabilityPublisher = new AvailabilityPublisher();
    private final WaitlistService waitlistService = new WaitlistService();


    /**
     * The complete booking workflow used by both kiosk & admin.
     */
    public Reservation createBooking(String name, String phone, String email, String address,
                                     Reservation reservation,
                                     List<AddOnType> selectedAddOns) {

        //  Locate or create guest
        Guest guest = guestService.createOrFindGuest(name, phone, email, address);

        //  Create loyalty account if needed
        Loyalty loyalty = loyaltyService.getOrCreate(guest.getFullName(),guest.getPhone());

        //  Persist reservation (DB)
        reservationService.saveNewReservation(reservation);

        // Add-ons
        for (AddOnType type : selectedAddOns) {
            addOnService.getAddOnsForReservation(reservation);
        }

        // Reload add-ons from DB
        List<AddOn> addons = addOnService.getAddOnsForReservation(reservation);

        //Calculate pricing
        PricingEngine engine = new PricingEngine(reservation, loyalty);
        double basePrice = engine.computeTotal(reservation);

        // Decorator: apply add-ons on top
        BillComponent bill = new BaseRoomBill(basePrice);
        for (AddOn addOn : addons) {
            bill = new AddOnItemDecorator(bill, addOn);
        }

        double finalTotal = bill.getCost();
        reservation.setTotalAmount(finalTotal);

        reservationService.updateReservation(reservation);

        finalizeCheckout(reservation);

        return reservation;
    }

    /**
     * Marks reservation checked-out and handles loyalty points.
     */
   /* public void finalizeCheckout(Reservation reservation) {
        Guest guest = guestService.findByPhone(reservation.getPhone()).orElse(null);
        if (guest != null) {
            loyaltyService.earnPoints(guest, reservation.getTotalAmount());
        }

        reservation.setStatus(ReservationStatus.CHECKED_OUT);
        reservationService.updateReservation(reservation);
    }
*/

    public void finalizeCheckout(Reservation reservation) {

        // 1. Loyalty
        Guest guest = guestService.findByPhone(reservation.getPhone()).orElse(null);
        if (guest != null) {
            loyaltyService.earnPoints(guest.getFullName(),guest.getPhone(), reservation.getTotalAmount());
        }

        /*
        // 2. Update reservation state
        reservation.setStatus(ReservationStatus.CHECKED_OUT);
        reservationService.updateReservation(reservation);

        // 3. Notify observers (room is now free)
        availabilityPublisher.notifyAvailable(reservation.getRoomType());

        // 4. Auto-offer next person in waitlist
        if (waitlistService.hasWaiting(reservation.getRoomType())) {
            WaitlistEntry next = waitlistService.popNext(reservation.getRoomType());

//            WaitlistEntry next = waitlistService.popNext(reservation.getRoomType()).get();

            System.out.println("Waitlist matched: Offering room to " + next.getGuestName());
            // later: auto-create draft reservation for next guest
        }*/
    }

    public List<RoomType> findAvailableRoomTypes(int guestCount) {
        return List.of(RoomType.values()).stream()
                .filter(t -> t.getMaxOccupancy() >= guestCount)
                .toList();
    }


    public Reservation saveBooking(BookingState state) {

        Reservation reservation = new Reservation();
        reservation.setGuestName(state.getGuestName());
        reservation.setPhone(state.getPhone());
        reservation.setRoomType(state.getRoomType());
        reservation.setCheckIn(state.getCheckIn());
        reservation.setCheckOut(state.getCheckOut());
        reservation.setStatus(ReservationStatus.BOOKED);
        reservation.setTotalAmount(state.computeGrandTotal());

        // USE ReservationService (your class already uses this)
        reservationService.saveNewReservation(reservation);

        return reservation;
    }



}
