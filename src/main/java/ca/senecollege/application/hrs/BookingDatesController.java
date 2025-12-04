package ca.senecollege.application.hrs;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;

import java.time.LocalDate;

/**
 * Controller for kiosk_2_book_dates.fxml.
 */
public class BookingDatesController {

    @FXML
    private DatePicker dpCheckIn;

    @FXML
    private DatePicker dpCheckOut;

    @FXML
    private Label errCheckIn;

    @FXML
    private Label errCheckOut;

    @FXML
    private ProgressBar progressBar;

    @FXML
    private Button btnBack;

    @FXML
    private Button btnNext;

    private final KioskNavigator navigator;
    private final BookingState state;
    private final BookingService bookingService;

    public BookingDatesController(KioskNavigator navigator, BookingState state,BookingService bookingService) {
        this.navigator = navigator;
        this.state = state;
        this.bookingService = bookingService;
    }

    @FXML
    private void initialize() {
        if (state.getCheckIn() != null) {
            dpCheckIn.setValue(state.getCheckIn());
        }
        if (state.getCheckOut() != null) {
            dpCheckOut.setValue(state.getCheckOut());
        }
        if (progressBar != null) {
            progressBar.setProgress(0.4);
        }
        if (btnBack != null) {
            btnBack.setOnAction(e -> navigator.showGuestCount());
        }
        if (btnNext != null) {
            btnNext.setOnAction(e -> onNext());
        }
    }

    private void onNext() {
        LocalDate in = dpCheckIn.getValue();
        LocalDate out = dpCheckOut.getValue();
        boolean valid = true;

        if (in == null) {
            if (errCheckIn != null) {
                errCheckIn.setText("Check-in date is required.");
                errCheckIn.setVisible(true);
            }
            valid = false;
        } else if (errCheckIn != null) {
            errCheckIn.setVisible(false);
        }

        if (out == null) {
            if (errCheckOut != null) {
                errCheckOut.setText("Check-out date is required.");
                errCheckOut.setVisible(true);
            }
            valid = false;
        } else if (errCheckOut != null) {
            errCheckOut.setVisible(false);
        }

        if (valid && !out.isAfter(in)) {
            if (errCheckOut != null) {
                errCheckOut.setText("Check-out must be after check-in.");
                errCheckOut.setVisible(true);
            }
            valid = false;
        }

        if (!valid) {
            return;
        }

        state.setCheckIn(in);
        state.setCheckOut(out);
        navigator.showAddOns();
    }
}