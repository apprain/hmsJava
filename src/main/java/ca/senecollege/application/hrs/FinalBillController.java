package ca.senecollege.application.hrs;

import ca.senecollege.application.hrs.billing.InvoiceData;
import ca.senecollege.application.hrs.billing.PaymentService;
import ca.senecollege.application.hrs.billing.PdfService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.io.IOException;

public class FinalBillController {

    @FXML
    private Button btnGenerateBill;

    @FXML private Label lblRoomCharges;
    @FXML private Label lblAddons;
    @FXML private Label lblTax;
    @FXML private Label lblTotal;
    @FXML private Label lblPaid;
    @FXML private Label lblBalance;
    @FXML private Label lblStatus;

    @FXML private Button btnCheckout;

    private Reservation reservation;

    private double roomCharge;
    private double addonTotal;
    private double taxAmount;
    private double totalAmount;
    private double paidAmount;
    private double balanceAmount;


    private final PaymentService paymentService = new PaymentService();
    private final ReservationService reservationService = new ReservationService();

    private final JpaReservationAddOnRepository addOnRepo = new JpaReservationAddOnRepository();


    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
        loadBillingSummary();
    }

    private void loadBillingSummary() {

        roomCharge = reservation.getRoomType().getBasePricePerNight();
        addonTotal = reservationService.getAddOnTotal(reservation.getId());
        taxAmount = (roomCharge + addonTotal) * 0.13;
        totalAmount = roomCharge + addonTotal + taxAmount;
        paidAmount = paymentService.getTotalPaid(reservation.getId());
        balanceAmount = totalAmount - paidAmount;

        lblRoomCharges.setText(String.format("%.2f", roomCharge));
        lblAddons.setText(String.format("%.2f", addonTotal));
        lblTax.setText(String.format("%.2f", taxAmount));
        lblTotal.setText(String.format("%.2f", totalAmount));
        lblPaid.setText(String.format("%.2f", paidAmount));
        lblBalance.setText(String.format("%.2f", balanceAmount));

        btnCheckout.setDisable(balanceAmount > 0);
        lblStatus.setText(balanceAmount == 0 ? "Ready for Checkout" : "Pending Payment");
    }


    @FXML
    private void initialize() {
        btnCheckout.setOnAction(e -> finalizeCheckout());
        btnGenerateBill.setOnAction(e -> generatePdf());
    }

    private void finalizeCheckout() {
        reservation.setStatus(ReservationStatus.CHECKED_OUT);
        reservationService.updateReservation(reservation);

        lblStatus.setText("Checkout Complete! Room is now available.");
        btnCheckout.setDisable(true);
    }

    private void generatePdf() {
        try {
            InvoiceData data = new InvoiceData(
                    reservation.getId(),
                    reservation.getGuestName(),
                    roomCharge,
                    addonTotal,
                    taxAmount,
                    totalAmount,
                    paidAmount,
                    balanceAmount
            );

            String file = "invoice_res_" + reservation.getId() + ".pdf";

            new PdfService().generateInvoice(file, data);

            Alert ok = new Alert(Alert.AlertType.INFORMATION,
                    "Invoice generated successfully:\n" + file);
            ok.showAndWait();

            openPdf(file);


        } catch (Exception ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to generate PDF").show();
        }
    }

    private void openPdf(String path) throws IOException {
        java.awt.Desktop.getDesktop().open(new java.io.File(path));
    }


}
