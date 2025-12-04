package ca.senecollege.application.hrs.billing;

import ca.senecollege.application.hrs.JpaLoyaltyRepository;
import ca.senecollege.application.hrs.LoyaltyRepository;
import ca.senecollege.application.hrs.LoyaltyService;
import ca.senecollege.application.hrs.Reservation;

import java.util.List;

public class PaymentService {

    private final PaymentRepository paymentRepo = new PaymentRepository();
    private final JpaLoyaltyRepository loyaltyRepo = new JpaLoyaltyRepository();

    public List<Payment> findPaymentsForReservation(Long reservationId) {
        return paymentRepo.findByReservation(reservationId);
    }

    // ---------------------------------------------------------------
    // Universal Save Payment (Cash, Card, Discount, Loyalty)
    // ---------------------------------------------------------------
    public void savePayment(Reservation reservation, double amount, PaymentMethod method, String notes) {

        // Redeem loyalty points
        if (method == PaymentMethod.LOYALTY_POINTS) {
            loyaltyService.redeemPoints(reservation.getPhone(), (int) amount);
        }

        // Save the payment
        Payment payment = new Payment(
                reservation.getId(),
                amount,
                method,
                notes
        );
        paymentRepo.save(payment);

        // ⭐ Earn loyalty points for normal payments
        if (method == PaymentMethod.CASH || method == PaymentMethod.CARD) {
            loyaltyService.earnPoints(reservation.getGuestName(), reservation.getPhone(), amount);
        }
    }



    //    private final JpaPaymentRepository paymentRepo = new JpaPaymentRepository();
    private final LoyaltyService loyaltyService = new LoyaltyService(loyaltyRepo);

    // ---------------------------------------------------------------
    // Get total paid
    // ---------------------------------------------------------------
    public double getTotalPaid(Reservation reservation) {
        return paymentRepo.getTotalPaid(reservation.getId());
    }

    public double getTotalPaid(Long reservationId) {
        return paymentRepo.getTotalPaid(reservationId);
    }

    // ---------------------------------------------------------------
    // Cash Payment
    // ---------------------------------------------------------------
    public void processCashPayment(Reservation reservation, double amount) {
        Payment p = new Payment(reservation.getId(), amount, PaymentMethod.CASH, "Cash Payment");
        paymentRepo.save(p);
    }

    // ---------------------------------------------------------------
    // Card Payment
    // ---------------------------------------------------------------
    public void processCardPayment(Reservation reservation, double amount) {
        Payment p = new Payment(reservation.getId(), amount, PaymentMethod.CARD, "Card Payment");
        paymentRepo.save(p);
    }

    // ---------------------------------------------------------------
    // Discount
    // ---------------------------------------------------------------
    public void applyDiscount(Reservation reservation, double amount) {
        Payment p = new Payment(reservation.getId(), amount, PaymentMethod.DISCOUNT, "Discount Applied");
        paymentRepo.save(p);
    }

    // ---------------------------------------------------------------
    // Loyalty Points Redemption
    // ---------------------------------------------------------------
    public void redeemLoyalty(Reservation reservation, int pointsUsed) {

        // Deduct points from LoyaltyAccount
        loyaltyService.redeemPoints(reservation.getPhone(), pointsUsed);

        // Store as payment event
        Payment p = new Payment(
                reservation.getId(),
                pointsUsed,
                PaymentMethod.LOYALTY_POINTS,
                "Loyalty Points Redeemed"
        );

        paymentRepo.save(p);
    }
}
