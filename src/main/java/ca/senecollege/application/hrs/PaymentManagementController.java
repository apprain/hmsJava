package ca.senecollege.application.hrs;

import ca.senecollege.application.hrs.billing.Payment;
import ca.senecollege.application.hrs.billing.PaymentMethod;
import ca.senecollege.application.hrs.billing.PaymentRepository;
import ca.senecollege.application.hrs.billing.PaymentService;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.List;

public class PaymentManagementController {

    @FXML private Button btnCheckout;
    @FXML private Button btnBack;


    // Top section labels
    @FXML private Label lblResId;
    @FXML private Label lblGuestName;
    @FXML private Label lblTotalBill;
    @FXML private Label lblBalance;
    @FXML private Label  lblLoyaltyPoints;

    // Payment entry fields
    @FXML private ChoiceBox<String> cbPaymentType;
    @FXML private TextField txtAmount;
    @FXML private ChoiceBox<String> cbTransactionType;
    @FXML private TextField txtRemarks;

    // Buttons
    @FXML private Button btnApply;
    @FXML private Button btnClose;

    // TableView
    @FXML private TableView<Payment> tblPayments;
    @FXML private TableColumn<Payment, String> colDate;
    @FXML private TableColumn<Payment, String> colType;
    @FXML private TableColumn<Payment, String> colTransaction;
    @FXML private TableColumn<Payment, Double> colAmount;
    @FXML private TableColumn<Payment, String> colRemarks;

    @FXML private Label lblCheckoutStatus;

    private Reservation reservation;
    private final PaymentService paymentService = new PaymentService();
    private final PaymentRepository paymentRepository = new PaymentRepository();
    private final ReservationService reservationService = new ReservationService();
    private final LoyaltyRepository loyaltyRepository = new JpaLoyaltyRepository();
    private final LoyaltyService loyaltyService = new LoyaltyService(loyaltyRepository);

    private AdminNavigator navigator;

    public void setNavigator(AdminNavigator navigator) {
        this.navigator = navigator;
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
        loadReservationInfo();
        loadPaymentHistory();
        updateCheckoutEligibility();
    }

    @FXML
    private void initialize() {

        // Process Payment
        btnApply.setOnAction(e -> processPayment());

        // Close (clear fields)
        btnClose.setOnAction(e -> clearFields());

        // Go back to reservation list
        btnBack.setOnAction(e -> {
            navigator.showReservationManagement();
        });

        // Checkout
        btnCheckout.setOnAction(e -> {
            reservation.setStatus(ReservationStatus.CHECKED_OUT);
            reservationService.updateReservation(reservation);

            Alert a = new Alert(Alert.AlertType.INFORMATION, "Guest Checked Out!");
            a.showAndWait();

            navigator.openFinalBilling(reservation);
        });

        // Table columns binders
        colDate.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getDate())
        );
        colType.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getMethod().name())
        );
        colTransaction.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getNotes())
        );
        colAmount.setCellValueFactory(data ->
                new SimpleDoubleProperty(data.getValue().getAmount()).asObject()
        );
        colRemarks.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getNotes())
        );
    }

    private void loadLoyaltyPoints() {
        JpaLoyaltyRepository loyaltyRepo = new JpaLoyaltyRepository();
        LoyaltyService loyaltyService = new LoyaltyService(loyaltyRepo);

        Loyalty acc = loyaltyService.findByPhone(reservation.getPhone());

        if (acc != null) {
            lblLoyaltyPoints.setText(String.valueOf(acc.getTotalPoints()));
            lblLoyaltyPoints.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
        } else {
            lblLoyaltyPoints.setText("0");
            lblLoyaltyPoints.setStyle("-fx-text-fill: gray;");
        }
    }



    // ----------------------------------------------------
    // LOAD RESERVATION HEADER INFO
    // ----------------------------------------------------
    private void loadReservationInfo() {
        lblResId.setText("RSV-" + reservation.getId());
        lblGuestName.setText(reservation.getGuestName());

        double total = reservation.getTotalAmount();
        double paid = paymentService.getTotalPaid(reservation.getId());
        double balance = total - paid;

        Loyalty acc = loyaltyService.findByPhone(reservation.getPhone());


        lblTotalBill.setText(String.format("%.2f", total));
        lblBalance.setText(String.format("%.2f", balance));
    }

    // ----------------------------------------------------
    // LOAD PAYMENT HISTORY TABLE
    // ----------------------------------------------------
    private void loadPaymentHistory() {
        List<Payment> payments = paymentRepository.findByReservation(reservation.getId());
        tblPayments.getItems().setAll(payments);

        loadLoyaltyPoints();
    }

    // ----------------------------------------------------
    // PROCESS PAYMENT
    // ----------------------------------------------------
    private void processPayment() {
        String type = cbPaymentType.getValue();
        String amt = txtAmount.getText();
        String txn = cbTransactionType.getValue();
        String notes = txtRemarks.getText();

        if (type == null || amt.isEmpty() || txn == null) {
            showError("Please fill all required fields.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amt);
        } catch (Exception e) {
            showError("Invalid amount entered.");
            return;
        }

        PaymentMethod method = PaymentMethod.valueOf(type.replace(" ", "_").toUpperCase());

        // Save payment
        paymentService.savePayment(reservation, amount, method, notes);

        // Refresh UI
        loadReservationInfo();
        loadPaymentHistory();
        updateCheckoutEligibility();
        clearFields();

        Alert ok = new Alert(Alert.AlertType.INFORMATION, "Payment Processed!");
        ok.showAndWait();
    }

    private void updateCheckoutEligibility() {
        double total = reservation.getTotalAmount();
        double paid = paymentService.getTotalPaid(reservation.getId());

        if (paid >= total) {
            lblCheckoutStatus.setText("Allowed");
            lblCheckoutStatus.setStyle("-fx-text-fill: green;");
            btnCheckout.setDisable(false);
        } else {
            lblCheckoutStatus.setText("Not Allowed");
            lblCheckoutStatus.setStyle("-fx-text-fill: red;");
            btnCheckout.setDisable(true);
        }
    }

    private void clearFields() {
        txtAmount.clear();
        txtRemarks.clear();
        cbPaymentType.setValue(null);
        cbTransactionType.setValue(null);
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.showAndWait();
    }
}
