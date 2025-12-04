package ca.senecollege.application.hrs;

import ca.senecollege.application.hrs.billing.PaymentService;

/**
 * Very small manual dependency injection container for the project.
 * Both kiosk and admin modules reuse the same services.
 */
public class ApplicationContext {

    private static final ApplicationContext INSTANCE = new ApplicationContext();

    public static ApplicationContext getInstance() {
        return INSTANCE;
    }

    private final AuthService authService = new AuthService();
    private final ReservationService reservationService = new ReservationService();
    private final BookingState bookingState = new BookingState();


    private final GuestService guestService = new GuestService();
    private final PaymentService paymentService = new PaymentService();
    private final AddOnService addOnService = new AddOnService();
    private final LoyaltyRepository loyaltyRepository = new JpaLoyaltyRepository();
    private final LoyaltyService loyaltyService = new LoyaltyService(loyaltyRepository);
    private final FeedbackService feedbackService = new FeedbackService();
    private final WaitlistService waitlistService = new WaitlistService();

    public GuestService getGuestService() { return guestService; }
    public PaymentService getPaymentService() { return paymentService; }
    public AddOnService getAddOnService() { return addOnService; }
    public LoyaltyService getLoyaltyService() { return loyaltyService; }
    public FeedbackService getFeedbackService() { return feedbackService; }
    public WaitlistService getWaitlistService() { return waitlistService; }

    private final BookingService bookingService = new BookingService();
    public AuthService getAuthService() {
        return authService;
    }
    public ReservationService getReservationService() {
        return reservationService;
    }
    public BookingState getBookingState() {
        return bookingState;
    }
    public BookingService getBookingService() { return bookingService; }


    private ApplicationContext() {
    }



}