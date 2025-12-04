package ca.senecollege.application.hrs;

import javafx.fxml.FXML;
import javafx.scene.control.*;

/**
 * Controller for kiosk_4_bookingdetails.fxml.
 */
public class GuestDetailsController {

    @FXML private TextField txtName;
    @FXML private Label errName;

    @FXML private TextField txtEmail;
    @FXML private Label errEmail;

    @FXML private TextField txtPhone;
    @FXML private Label errPhone;

    @FXML private TextField txtIdType;
    @FXML private TextField txtIdNumber;

    @FXML private TextField txtDob;
    @FXML private TextField txtGender;

    @FXML private TextField txtAddress;
    @FXML private TextField txtCity;
    @FXML private TextField txtCountry;
    @FXML private TextField txtPostal;

    @FXML private CheckBox chkAgree;
    @FXML private Label errTerms;

    @FXML private Button btnBack;
    @FXML private Button btnConfirm;

    @FXML private ProgressBar progressBar;

    private final KioskNavigator navigator;
    private final BookingState state;
    private final BookingService bookingService;

    /**
     * Constructor called by KioskNavigator.
     * bookingService is injected manually from ApplicationContext.
     */
    public GuestDetailsController(KioskNavigator navigator, BookingState state) {
        this.navigator = navigator;
        this.state = state;
        this.bookingService = ApplicationContext.getInstance().getBookingService();
    }

    @FXML
    private void initialize() {

        // Progress indicator
        if (progressBar != null) {
            progressBar.setProgress(0.8);
        }

        // Navigation buttons
        if (btnBack != null) {
            btnBack.setOnAction(e -> navigator.showAddOns());
        }

        if (btnConfirm != null) {
            btnConfirm.setOnAction(e -> onNext());
        }

        // Restore saved state if returning back
        if (txtName != null) txtName.setText(nullSafe(state.getGuestName()));
        if (txtEmail != null) txtEmail.setText(nullSafe(state.getEmail()));
        if (txtPhone != null) txtPhone.setText(nullSafe(state.getPhone()));
        if (txtAddress != null) txtAddress.setText(nullSafe(state.getAddress()));
        if (txtCity != null) txtCity.setText(nullSafe(state.getCity()));
        if (txtCountry != null) txtCountry.setText(nullSafe(state.getCountry()));
        if (txtPostal != null) txtPostal.setText(nullSafe(state.getPostalCode()));
    }

    /**
     * Null-safe string helper
     */
    private String nullSafe(String s) {
        return s == null ? "" : s;
    }

    /**
     * Called when pressing Confirm Booking
     */
    private void onNext() {

        // Null-safe reads (fixes your crash)
        String name = txtName.getText() == null ? "" : txtName.getText().trim();
        String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();
        String phone = txtPhone.getText() == null ? "" : txtPhone.getText().trim();

        boolean valid = true;

        // Name validation
        if (name.isEmpty()) {
            errName.setText("Name is required.");
            errName.setVisible(true);
            valid = false;
        } else {
            errName.setVisible(false);
        }

        // Email validation
        if (email.isEmpty() || !email.contains("@")) {
            errEmail.setText("Valid email is required.");
            errEmail.setVisible(true);
            valid = false;
        } else {
            errEmail.setVisible(false);
        }

        // Phone validation
        if (phone.isEmpty()) {
            errPhone.setText("Phone is required.");
            errPhone.setVisible(true);
            valid = false;
        } else {
            errPhone.setVisible(false);
        }

        // Terms validation
        if (!chkAgree.isSelected()) {
            errTerms.setText("You must agree before continuing.");
            errTerms.setVisible(true);
            valid = false;
        } else {
            errTerms.setVisible(false);
        }

        if (!valid) {
            return;
        }

        // Save guest details into BookingState
        state.setGuestName(name);
        state.setEmail(email);
        state.setPhone(phone);

        state.setAddress(txtAddress.getText());
        state.setCity(txtCity.getText());
        state.setCountry(txtCountry.getText());
        state.setPostalCode(txtPostal.getText());

        // Optional fields
        // You can later store ID type, ID number, DOB, gender if needed

        // Navigate to Room Selection
        navigator.showRoomSelection();
    }
}
