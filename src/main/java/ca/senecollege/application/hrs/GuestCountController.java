package ca.senecollege.application.hrs;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;

/**
 * Controller for kiosk_1_book_guest_count.fxml.
 */
public class GuestCountController {

    @FXML
    private Spinner<Integer> spnAdults;

    @FXML
    private Spinner<Integer> spnChildren;

    @FXML
    private Label errAdults;

    @FXML
    private Label errChildren;

    @FXML
    private ProgressBar progressBar;

    @FXML
    private Button btnBack;

    @FXML
    private Button btnNext;

    private final KioskNavigator navigator;
    private final BookingState state;
    private final BookingService bookingService;

    public GuestCountController(KioskNavigator navigator,
                                BookingState state,
                                BookingService bookingService) {
        this.navigator = navigator;
        this.state = state;
        this.bookingService = bookingService;     // ✅ store for later use
    }

    @FXML
    private void initialize() {
        if (spnAdults != null) {
            spnAdults.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, Math.max(1, state.getAdults())));
        }
        if (spnChildren != null) {
            spnChildren.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 10, state.getChildren()));
        }
        if (progressBar != null) {
            progressBar.setProgress(0.4);
        }
        if (btnBack != null) {
            btnBack.setOnAction(e -> navigator.showIntro());
        }
        if (btnNext != null) {
            btnNext.setOnAction(e -> onNext());
        }
    }

    private void onNext() {
        int adults = spnAdults.getValue();
        int children = spnChildren.getValue();

        boolean valid = true;
        if (adults <= 0) {
            if (errAdults != null) {
                errAdults.setText("At least one adult is required.");
                errAdults.setVisible(true);
            }
            valid = false;
        } else if (errAdults != null) {
            errAdults.setVisible(false);
        }

        if (children < 0) {
            if (errChildren != null) {
                errChildren.setText("Children cannot be negative.");
                errChildren.setVisible(true);
            }
            valid = false;
        } else if (errChildren != null) {
            errChildren.setVisible(false);
        }

        if (!valid) {
            return;
        }

        state.setAdults(adults);
        state.setChildren(children);
        navigator.showDates();
    }
}