package ca.senecollege.application.hrs;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for admin_2_manage_reservation.fxml.
 * Provides basic searching and table population.
 */
public class AdminReservationController {

    @FXML
    private Button btnLogout;

    @FXML
    private TextField txtName;

    @FXML
    private TextField txtPhone;

    @FXML
    private DatePicker dpFrom;

    @FXML
    private DatePicker dpTo;

    @FXML
    private ComboBox<ReservationStatus> cbStatus;

    @FXML
    private Button btnSearch;

    @FXML
    private Button btnReset, btnManageFeedback, btnWaitlist,btnReports;



    @FXML
    private TableView<Reservation> tblReservations;

    @FXML
    private TableColumn<Reservation, Long> colId;

    @FXML
    private TableColumn<Reservation, String> colGuestName;

    @FXML
    private TableColumn<Reservation, String> colPhone;

    @FXML
    private TableColumn<Reservation, String> colRoomType;

    @FXML
    private TableColumn<Reservation, String> colCheckIn;

    @FXML
    private TableColumn<Reservation, String> colCheckOut;

    @FXML
    private TableColumn<Reservation, String> colStatus;

    @FXML
    private TableColumn<Reservation, String> colTotal;

    @FXML
    private Button btnPrev;

    @FXML
    private Button btnNext;

    @FXML
    private Label lblPageInfo;

    @FXML
    private Button btnPayment;

    @FXML
    private Button btnEdit;

    @FXML
    private Button btnCancel;

    private AdminNavigator navigator;
    private final ReservationService reservationService;

    private final ObservableList<Reservation> data = FXCollections.observableArrayList();
    private final DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");


    public void setNavigator(AdminNavigator navigator) {
        this.navigator = navigator;
    }




    public AdminReservationController(AdminNavigator navigator, ReservationService reservationService) {
        this.navigator = navigator;
        this.reservationService = reservationService;
    }

    @FXML
    private void initialize() {
        // status combo
        if (cbStatus != null) {
            cbStatus.getItems().setAll(ReservationStatus.values());
            cbStatus.setConverter(new StringConverter<>() {
                @Override
                public String toString(ReservationStatus object) {
                    return object == null ? "" : object.name();
                }

                @Override
                public ReservationStatus fromString(String string) {
                    return string == null || string.isBlank()
                            ? null
                            : ReservationStatus.valueOf(string);
                }
            });
        }



        // Table columns
        if (tblReservations != null) {
            if (colId != null) {
                colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
            }
            if (colGuestName != null) {
                colGuestName.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getGuestName()));
            }
            if (colPhone != null) {
                colPhone.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getPhone()));
            }
            if (colRoomType != null) {
                colRoomType.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getRoomType().getLabel()));
            }
            if (colCheckIn != null) {
                colCheckIn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
                        formatDate(c.getValue().getCheckIn())));
            }
            if (colCheckOut != null) {
                colCheckOut.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
                        formatDate(c.getValue().getCheckOut())));
            }
            if (colStatus != null) {
                colStatus.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
                        c.getValue().getStatus().name()));
            }
            if (colTotal != null) {
                colTotal.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
                        String.format("$%.2f", c.getValue().getTotalAmount())));
            }

            tblReservations.setItems(data);
        }

        // Buttons
        if (btnLogout != null) {
            btnLogout.setOnAction(e -> navigator.logout());
        }
        if (btnSearch != null) {
            btnSearch.setOnAction(e -> refreshTable());
        }
        if (btnReset != null) {
            btnReset.setOnAction(e -> resetFilters());
        }


        if (btnWaitlist != null) {
             btnWaitlist.setOnAction(e -> navigator.showWaitlistDashboard());
        }

        if (btnPayment != null) {

            btnPayment.setOnAction(e -> {
                Reservation selected = tblReservations.getSelectionModel().getSelectedItem();
                if (selected == null) {
                    showAlert("Please select a reservation first.");
                    return;
                }
                navigator.showPaymentManagement(selected);
            });


            //btnPayment.setOnAction(e -> showInfo("New reservation flow is not fully implemented in this demo."));
        }
        if (btnEdit != null) {


            btnEdit.setOnAction(e -> {
                Reservation selected = tblReservations.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    navigator.showEditReservation(selected);
                }
            });


        }

        if (btnReports != null) {

            btnReports.setOnAction(e -> navigator.showReportsWindow());

        }


        if (btnCancel != null) {
            btnCancel.setOnAction(e -> showInfo("Cancel reservation flow is not fully implemented in this demo."));
        }

       if (btnManageFeedback != null) {
           btnManageFeedback.setOnAction(e -> {

               navigator.showFeedbackList();

           });
        }

        resetFilters();
        refreshTable();
    }

    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        a.showAndWait();
    }


    private void resetFilters() {
        if (txtName != null) txtName.setText("");
        if (txtPhone != null) txtPhone.setText("");
        if (dpFrom != null) dpFrom.setValue(null);
        if (dpTo != null) dpTo.setValue(null);
        if (cbStatus != null) cbStatus.setValue(null);
    }

    private void refreshTable() {
        String name = txtName != null ? txtName.getText().trim() : "";
        String phone = txtPhone != null ? txtPhone.getText().trim() : "";
        LocalDate from = dpFrom != null ? dpFrom.getValue() : null;
        LocalDate to = dpTo != null ? dpTo.getValue() : null;
        ReservationStatus status = cbStatus != null ? cbStatus.getValue() : null;

        List<Reservation> results = reservationService.search(
                name.isEmpty() ? null : name,
                phone.isEmpty() ? null : phone,
                from, to, status);

        data.setAll(results);

        if (lblPageInfo != null) {
            lblPageInfo.setText("Records: " + results.size());
        }
    }

    private String formatDate(java.time.LocalDate d) {
        return d == null ? "" : d.format(dateFmt);
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.setHeaderText("Reza Inns");
        alert.showAndWait();
    }
}