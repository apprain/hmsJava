package ca.senecollege.application.hrs;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;

import java.util.ArrayList;

/**
 * Controller for kiosk_6_confirmation_done.fxml.
 */
public class ConfirmationController {

    @FXML
    private Label lblGuestName;

    @FXML
    private Label lblRoomType;

    @FXML
    private Label lblNights;

    @FXML
    private Label lblAddons;

    @FXML
    private Label lblTotal;

    @FXML
    private Button btnFinish;

    @FXML
    private ProgressBar progressBar;

    private final KioskNavigator navigator;
    private final BookingState state;
    private final BookingService bookingService;

    public ConfirmationController(KioskNavigator navigator,
                                  BookingState state,
                                  BookingService bookingService) {
        this.navigator = navigator;
        this.state = state;
        this.bookingService = bookingService;
    }

    @FXML
    private void initialize() {

        if (progressBar != null) {
            progressBar.setProgress(1.0);
        }

        if (lblGuestName != null) {
            lblGuestName.setText("Guest Name: " + state.getGuestName());
        }

        if (lblRoomType != null && state.getRoomType() != null) {
            lblRoomType.setText("Room Type: " + state.getRoomType().getLabel());
        }

        if (lblNights != null) {
            lblNights.setText("Nights: " + state.getNights());
        }

        if (lblAddons != null) {
            String addons = state.getAddOns().isEmpty()
                    ? "None"
                    : String.join(", ", state.getAddOns().stream().map(AddOnType::getLabel).toList());
            lblAddons.setText("Add-ons: " + addons);
        }

        if (lblTotal != null) {
            lblTotal.setText(String.format("Total Amount: $%.2f", state.computeGrandTotal()));
        }

        // ⬇ Real booking finalization happens here
        if (btnFinish != null) {
            btnFinish.setOnAction(e -> handleConfirmBooking());
        }
    }

    private void handleConfirmBooking() {

        Reservation reservation = new Reservation(
                null,
                state.getGuestName(),
                state.getPhone(),
                state.getRoomType(),
                state.getCheckIn(),
                state.getCheckOut(),
                ReservationStatus.BOOKED,
                0.0
        );

        Reservation saved = bookingService.createBooking(
                state.getGuestName(),
                state.getPhone(),
                state.getEmail(),
                state.getAddress(),
                reservation,
                new ArrayList<>(state.getAddOns())
        );

        // optional — clear kiosk state
        state.getAddOns().clear();
        state.setRoomType(null);
        state.resetAll();

        navigator.showIntro();
    }
}
