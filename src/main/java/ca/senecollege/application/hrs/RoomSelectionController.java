package ca.senecollege.application.hrs;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * FINAL controller for kiosk_5_roomselection.fxml.
 * - Uses hard-coded 10 rooms (no DB)
 * - Populates both Promo and All Rooms tables
 * - Updates BookingState with selected RoomType
 */
public class RoomSelectionController {

    // Summary labels
    @FXML private Label lblDates;
    @FXML private Label lblNights;
    @FXML private Label lblGuest;
    @FXML private Label lblAddons;
    @FXML private Label lblTotal;

    // Tables
    @FXML private TableView<Room> tblPromoRooms;
    @FXML private TableColumn<Room, String> colPromoType;
    @FXML private TableColumn<Room, String> colPromoPrice;
    @FXML private TableColumn<Room, String> colPromoSelect;

    @FXML private TableView<Room> tblAllRooms;
    @FXML private TableColumn<Room, String> colRoomType;
    @FXML private TableColumn<Room, String> colRoomOccupancy;
    @FXML private TableColumn<Room, String> colRoomPrice;
    @FXML private TableColumn<Room, String> colRoomQty;

    // Mode
    @FXML private RadioButton rbAuto;
    @FXML private RadioButton rbManual;

    // Nav buttons
    @FXML private Button btnBack;
    @FXML private Button btnNext;

    @FXML private ProgressBar progressBar;

    private final KioskNavigator navigator;
    private final BookingState state;

    // Selected room type
    private RoomType selectedRoomType;
    private final BookingService bookingService;

    // Hard-coded 10 rooms
    private static final List<Room> ALL_ROOMS = List.of(
            new Room(101, RoomType.SINGLE),
            new Room(102, RoomType.SINGLE),
            new Room(103, RoomType.DOUBLE),
            new Room(104, RoomType.DOUBLE),
            new Room(201, RoomType.DELUXE),
            new Room(202, RoomType.DELUXE),
            new Room(301, RoomType.PENTHOUSE),
            new Room(302, RoomType.PENTHOUSE),
            new Room(401, RoomType.DOUBLE),
            new Room(402, RoomType.SINGLE)
    );

    public RoomSelectionController(KioskNavigator navigator, BookingState state) {
        this.navigator = navigator;
        this.state = state;
        this.bookingService = ApplicationContext.getInstance().getBookingService();
    }

    @FXML
    private void initialize() {

        if (progressBar != null) {
            progressBar.setProgress(1.0);
        }

        // Toggle group for auto / manual
        ToggleGroup group = new ToggleGroup();
        rbAuto.setToggleGroup(group);
        rbManual.setToggleGroup(group);
        rbAuto.setSelected(true);

        // Buttons
        btnBack.setOnAction(e -> navigator.showGuestDetails());
        btnNext.setOnAction(e -> onNext());

        // Fill summary
        lblDates.setText("From: " + state.getCheckIn() + "   To: " + state.getCheckOut());
        lblNights.setText("Nights: " + state.getNights());
        lblGuest.setText("Guest: " + state.getGuestName());

        if (state.getAddOns().isEmpty()) {
            lblAddons.setText("Add-ons: None");
        } else {
            String addons = state.getAddOns().stream()
                    .map(AddOnType::getLabel)
                    .collect(Collectors.joining(", "));
            lblAddons.setText("Add-ons: " + addons);
        }

        updateTotalLabel();

        configureTables();
        populateTables();
        autoSelectBestIfNeeded();
    }

    private void configureTables() {
        // Promo table
        colPromoType.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getTypeLabel()));
        colPromoPrice.setCellValueFactory(cell -> {
            double base = cell.getValue().getPricePerNight();
            double promo = base * 0.9; // 10% off promo
            return new SimpleStringProperty(String.format("$%.2f", promo));
        });
        colPromoSelect.setCellValueFactory(cell ->
                new SimpleStringProperty("Promo"));

        // All rooms table
        colRoomType.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getTypeLabel()));
        colRoomOccupancy.setCellValueFactory(cell ->
                new SimpleStringProperty(String.valueOf(cell.getValue().getOccupancy())));
        colRoomPrice.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("$%.2f", cell.getValue().getPricePerNight())));
        colRoomQty.setCellValueFactory(cell ->
                new SimpleStringProperty("1"));

        // Selection listeners
        tblAllRooms.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectRoom(newVal);
                // Clear promo selection to avoid confusion
                tblPromoRooms.getSelectionModel().clearSelection();
            }
        });

        tblPromoRooms.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectRoom(newVal);
                // Clear all-rooms selection
                tblAllRooms.getSelectionModel().clearSelection();
            }
        });
    }

    private void populateTables() {
        int guestCount = state.getGuestCount();

        // Filter by occupancy
        List<Room> matching = ALL_ROOMS.stream()
                .filter(r -> r.getOccupancy() >= guestCount)
                .sorted(Comparator.comparingDouble(Room::getPricePerNight))
                .toList();

        tblAllRooms.getItems().setAll(matching);

        // Promo = up to 3 cheapest options
        List<Room> promos = matching.stream()
                .limit(3)
                .toList();

        tblPromoRooms.getItems().setAll(promos);
    }

    private void autoSelectBestIfNeeded() {
        int guestCount = state.getGuestCount();

        List<Room> matching = ALL_ROOMS.stream()
                .filter(r -> r.getOccupancy() >= guestCount)
                .sorted(Comparator.comparingDouble(Room::getPricePerNight))
                .toList();

        if (!matching.isEmpty()) {
            Room best = matching.get(0);
            selectRoom(best);
            // Highlight in promo or all table if present
            if (tblPromoRooms.getItems().contains(best)) {
                tblPromoRooms.getSelectionModel().select(best);
            } else {
                tblAllRooms.getSelectionModel().select(best);
            }
        }
    }

    private void selectRoom(Room room) {
        selectedRoomType = room.getRoomType();
        state.setRoomType(selectedRoomType);
        updateTotalLabel();
    }

    private void updateTotalLabel() {
        double total = state.computeGrandTotal();
        lblTotal.setText(String.format("Total: $%.2f", total));
    }

    private void onNext() {
        if (selectedRoomType == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Please select a room to continue.");
            alert.showAndWait();
            return;
        }

        // RoomType already stored in state
        navigator.showConfirmation();
    }
}
