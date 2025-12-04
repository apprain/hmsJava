package ca.senecollege.application.hrs;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class AdminEditReservationController {

    @FXML private TextField txtGuestName;
    @FXML private TextField txtPhone;

    @FXML private ComboBox<RoomType> cbRoomType;
    @FXML private DatePicker dpCheckIn;
    @FXML private DatePicker dpCheckOut;

    @FXML private CheckBox chkWifi;
    @FXML private CheckBox chkBreakfast;
    @FXML private CheckBox chkParking;
    @FXML private CheckBox chkSpa;

    @FXML private Label lblTotal;
    @FXML private Button btnSave;
    @FXML private Button btnCancel;

    private AdminNavigator navigator;
    private Reservation reservation;

    private final ReservationService reservationService = new ReservationService();
    private final AddOnService addOnService = new AddOnService();

    // JavaFX needs a no-arg constructor for FXML
    public AdminEditReservationController() { }

    public void setContext(AdminNavigator navigator, Reservation reservation) {
       this.navigator = navigator;
       this.reservation = reservation;
        System.out.println("ID444 = " + reservation.getId());
        System.out.println("Name44 = " + reservation.getGuestName());
        loadReservationToForm();
    }

    @FXML
    private void initialize() {
        // Populate room types
        cbRoomType.setItems(FXCollections.observableArrayList(RoomType.values()));

        // Recalculate price when these change
        if (cbRoomType != null) {
            cbRoomType.valueProperty().addListener((obs, o, n) -> updatePrice());
        }
        if (dpCheckIn != null) {
            dpCheckIn.valueProperty().addListener((obs, o, n) -> updatePrice());
        }
        if (dpCheckOut != null) {
            dpCheckOut.valueProperty().addListener((obs, o, n) -> updatePrice());
        }

        if (chkWifi != null) chkWifi.setOnAction(e -> updatePrice());
        if (chkBreakfast != null) chkBreakfast.setOnAction(e -> updatePrice());
        if (chkParking != null) chkParking.setOnAction(e -> updatePrice());
        if (chkSpa != null) chkSpa.setOnAction(e -> updatePrice());

        if (btnSave != null) {
            btnSave.setOnAction(e -> saveChanges());
        }
        if (btnCancel != null) {
            btnCancel.setOnAction(e -> closeWindow());
        }

        if (reservation != null) {
            loadReservationToForm();
        }
    }

    /**
     * Called from AdminNavigator after loading the FXML.
     */
    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
      //  System.out.println("XXXXXXXXXXXXXXXXXXXXXXx = " + reservation.getId());
        // If the UI is already initialized, populate it now
        if (cbRoomType != null)
        {
            loadReservationToForm();
        }
    }




    // -------------------------------------------------------------------------
    // Load reservation values into UI controls
    // -------------------------------------------------------------------------
    private void loadReservationToForm() {
        if (reservation == null) return;

        txtGuestName.setText(reservation.getGuestName());
        txtPhone.setText(reservation.getPhone());

        cbRoomType.setValue(reservation.getRoomType());
        dpCheckIn.setValue(reservation.getCheckIn());
        dpCheckOut.setValue(reservation.getCheckOut());

        // load add-ons
        chkWifi.setSelected(hasAddon(AddOnType.WIFI));
        chkBreakfast.setSelected(hasAddon(AddOnType.BREAKFAST));
        chkParking.setSelected(hasAddon(AddOnType.PARKING));
        chkSpa.setSelected(hasAddon(AddOnType.SPA));

        updatePrice();
    }

    private boolean hasAddon(AddOnType type) {
        return addOnService.getAddOnsForReservation(reservation).stream()
                .anyMatch(a -> a.getType() == type);
    }

    // -------------------------------------------------------------------------
    // Pricing logic (simple, no external factory)
    // -------------------------------------------------------------------------
    private void updatePrice() {
        double total = calculateCurrentTotal();
        lblTotal.setText(String.format("$%.2f", total));
    }

    private double calculateCurrentTotal() {
        RoomType roomType = cbRoomType.getValue();
        LocalDate ci = dpCheckIn.getValue();
        LocalDate co = dpCheckOut.getValue();

        if (roomType == null || ci == null || co == null) {
            return 0.0;
        }

        long nights = ChronoUnit.DAYS.between(ci, co);
        if (nights <= 0) {
            nights = 1; // minimum 1 night
        }

        double basePerNight = roomType.getBasePricePerNight();
        double base = basePerNight * nights;

        // We'll treat add-ons as per-night prices too
        double addOnPerNight = 0.0;
        if (chkWifi.isSelected()) addOnPerNight += AddOnType.WIFI.getPrice();
        if (chkBreakfast.isSelected()) addOnPerNight += AddOnType.BREAKFAST.getPrice();
        if (chkParking.isSelected()) addOnPerNight += AddOnType.PARKING.getPrice();
        if (chkSpa.isSelected()) addOnPerNight += AddOnType.SPA.getPrice();

        double addOnTotal = addOnPerNight * nights;

        return base + addOnTotal;
    }

    // -------------------------------------------------------------------------
    // Save updates to DB
    // -------------------------------------------------------------------------
    private void saveChanges() {
        if (reservation == null) {
            showAlert(Alert.AlertType.ERROR, "No reservation loaded.");
            return;
        }

        if (cbRoomType.getValue() == null || dpCheckIn.getValue() == null || dpCheckOut.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Room type and dates are required.");
            return;
        }

        reservation.setGuestName(txtGuestName.getText().trim());
        reservation.setPhone(txtPhone.getText().trim());
        reservation.setRoomType(cbRoomType.getValue());
        reservation.setCheckIn(dpCheckIn.getValue());
        reservation.setCheckOut(dpCheckOut.getValue());

        // Remove existing add-ons
        addOnService.clearReservationAddOns(reservation);

        // Add updated add-ons
        if (chkWifi.isSelected()) addOnService.addAddOnToReservation(reservation, AddOnType.WIFI);
        if (chkBreakfast.isSelected()) addOnService.addAddOnToReservation(reservation, AddOnType.BREAKFAST);
        if (chkParking.isSelected()) addOnService.addAddOnToReservation(reservation, AddOnType.PARKING);
        if (chkSpa.isSelected()) addOnService.addAddOnToReservation(reservation, AddOnType.SPA);

        // Recalculate & update total
        double total = calculateCurrentTotal();
        reservation.setTotalAmount(total);
        reservationService.updateReservation(reservation);

        // Success alert
        showAlert(Alert.AlertType.INFORMATION, "Reservation updated successfully!");

        // Close only edit window
        Stage stage = (Stage) btnSave.getScene().getWindow();
        stage.close();

        // Return to admin screen
        navigator.showReservationManagement();
    }


    private void closeWindow() {

        navigator.showReservationManagement();
       // Stage stage = (Stage) btnCancel.getScene().getWindow();
       // stage.close();
    }

    private void showAlert(Alert.AlertType type, String msg) {
        Alert a = new Alert(type, msg, ButtonType.OK);
        a.showAndWait();
    }
}
