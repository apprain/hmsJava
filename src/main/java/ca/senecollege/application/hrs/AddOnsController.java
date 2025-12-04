package ca.senecollege.application.hrs;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ProgressBar;

/**
 * Controller for kiosk_3_book_addons.fxml.
 */
public class AddOnsController {

    @FXML
    private CheckBox chkWifi;

    @FXML
    private CheckBox chkBreakfast;

    @FXML
    private CheckBox chkParking;

    @FXML
    private CheckBox chkSpa;

    @FXML
    private ProgressBar progressBar;

    @FXML
    private Button btnBack;

    @FXML
    private Button btnNext;

    private final KioskNavigator navigator;
    private final BookingState state;
    private final BookingService bookingService;

    public AddOnsController(KioskNavigator navigator, BookingState state, BookingService bookingService) {
        this.navigator = navigator;
        this.state = state;
        this.bookingService = bookingService;
    }

    @FXML
    private void initialize() {
        if (progressBar != null) {
            progressBar.setProgress(0.6);
        }
        if (btnBack != null) {
            btnBack.setOnAction(e -> navigator.showDates());
        }
        if (btnNext != null) {
            btnNext.setOnAction(e -> onNext());
        }

        // Restore previous selections
        if (chkWifi != null) chkWifi.setSelected(state.getAddOns().contains(AddOnType.WIFI));
        if (chkBreakfast != null) chkBreakfast.setSelected(state.getAddOns().contains(AddOnType.BREAKFAST));
        if (chkParking != null) chkParking.setSelected(state.getAddOns().contains(AddOnType.PARKING));
        if (chkSpa != null) chkSpa.setSelected(state.getAddOns().contains(AddOnType.SPA));
    }

    private void onNext() {
        state.getAddOns().clear();
        if (chkWifi != null && chkWifi.isSelected()) state.getAddOns().add(AddOnType.WIFI);
        if (chkBreakfast != null && chkBreakfast.isSelected()) state.getAddOns().add(AddOnType.BREAKFAST);
        if (chkParking != null && chkParking.isSelected()) state.getAddOns().add(AddOnType.PARKING);
        if (chkSpa != null && chkSpa.isSelected()) state.getAddOns().add(AddOnType.SPA);

        navigator.showGuestDetails();
    }
}