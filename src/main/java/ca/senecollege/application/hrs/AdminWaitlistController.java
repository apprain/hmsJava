package ca.senecollege.application.hrs;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;

public class AdminWaitlistController {

    @FXML private TextField txtGuestName;
    @FXML private TextField txtPhone;
    @FXML private ChoiceBox<String> cbRoomType;
    @FXML private DatePicker dpFrom;
    @FXML private DatePicker dpTo;
    @FXML private TextField txtNotes;

    @FXML private Button btnAdd;
    @FXML private Button btnClear;
    @FXML private Button btnBack;

    @FXML private TableView<WaitlistEntry> tblWaitlist;
    @FXML private TableColumn<WaitlistEntry, String> colGuest;
    @FXML private TableColumn<WaitlistEntry, String> colPhone;
    @FXML private TableColumn<WaitlistEntry, String> colRoomType;
    @FXML private TableColumn<WaitlistEntry, String> colFrom;
    @FXML private TableColumn<WaitlistEntry, String> colTo;
    @FXML private TableColumn<WaitlistEntry, String> colStatus;
    @FXML private TableColumn<WaitlistEntry, String> colNotes;

    @FXML private Button btnConvert;
    @FXML private Button btnRemove;
    @FXML private Label lblCount;

    private final WaitlistService service = new WaitlistService();
    private AdminNavigator navigator;

    public void setNavigator(AdminNavigator navigator) {
        this.navigator = navigator;
    }

    @FXML
    private void initialize() {

        // -------------------------------
        // Table Column Mappings
        // -------------------------------
        colGuest.setCellValueFactory(new PropertyValueFactory<>("guestName"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colRoomType.setCellValueFactory(new PropertyValueFactory<>("roomType"));
        colFrom.setCellValueFactory(e -> new SimpleStringProperty(e.getValue().getCheckIn().toString()));
        colTo.setCellValueFactory(e -> new SimpleStringProperty(e.getValue().getCheckOut().toString()));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colNotes.setCellValueFactory(new PropertyValueFactory<>("notes"));

        loadWaitlistTable();

        // --------------------------------
        // Add Entry
        // --------------------------------
        btnAdd.setOnAction(e -> addEntry());

        // --------------------------------
        // Clear Form
        // --------------------------------
        btnClear.setOnAction(e -> clearForm());

        // --------------------------------
        // Remove Entry
        // --------------------------------
        btnRemove.setOnAction(e -> removeEntry());

        // --------------------------------
        // Convert to Reservation
        // --------------------------------
        btnConvert.setOnAction(e -> convertToReservation());

        // --------------------------------
        // Back
        // --------------------------------
        btnBack.setOnAction(e -> {
            if (navigator != null) {
                navigator.showReservationDashboard();
            }
        });
    }

    // ---------------------------------------------------
    // LOAD TABLE
    // ---------------------------------------------------
    private void loadWaitlistTable() {
        tblWaitlist.getItems().setAll(service.findAll());
        lblCount.setText("Total: " + tblWaitlist.getItems().size() + " entries");
    }

    // ---------------------------------------------------
    // ADD ENTRY
    // ---------------------------------------------------
    private void addEntry() {
        if (txtGuestName.getText().isEmpty() || txtPhone.getText().isEmpty()
                || cbRoomType.getValue() == null
                || dpFrom.getValue() == null || dpTo.getValue() == null) {

            showAlert("Missing Data", "Please fill all required fields.");
            return;
        }

        WaitlistEntry entry = new WaitlistEntry();
        entry.setGuestName(txtGuestName.getText());
        entry.setPhone(txtPhone.getText());
        entry.setRoomType(cbRoomType.getValue());
        entry.setCheckIn(dpFrom.getValue());
        entry.setCheckOut(dpTo.getValue());
        entry.setNotes(txtNotes.getText());
        entry.setStatus("WAITING");

        service.save(entry);

        loadWaitlistTable();
        clearForm();

        showAlert("Success", "Guest added to waitlist.");
    }

    // ---------------------------------------------------
    // CLEAR FORM
    // ---------------------------------------------------
    private void clearForm() {
        txtGuestName.clear();
        txtPhone.clear();
        cbRoomType.setValue(null);
        dpFrom.setValue(null);
        dpTo.setValue(null);
        txtNotes.clear();
    }

    // ---------------------------------------------------
    // REMOVE ENTRY
    // ---------------------------------------------------
    private void removeEntry() {
        WaitlistEntry entry = tblWaitlist.getSelectionModel().getSelectedItem();
        if (entry == null) {
            showAlert("Error", "Select an entry to remove.");
            return;
        }

        service.delete(entry.getId());
        loadWaitlistTable();
    }

    // ---------------------------------------------------
    // CONVERT TO RESERVATION
    // ---------------------------------------------------
    private void convertToReservation() {
        WaitlistEntry entry = tblWaitlist.getSelectionModel().getSelectedItem();
        if (entry == null) {
            showAlert("Error", "Select a waitlist entry to convert.");
            return;
        }

        // Convert to Reservation object
        Reservation reservation = new Reservation(
                null,
                entry.getGuestName(),
                entry.getPhone(),
                RoomType.fromLabel(entry.getRoomType()),
                entry.getCheckIn(),
                entry.getCheckOut(),
                ReservationStatus.BOOKED,
                0.0
        );

        new ReservationService().saveNewReservation(reservation);

        entry.setStatus("CONVERTED");
        service.save(entry);

        loadWaitlistTable();

        showAlert("Success", "Converted to active Reservation.");
    }

    // ---------------------------------------------------
    // UTILITY ALERT
    // ---------------------------------------------------
    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
