package ca.senecollege.application.hrs;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

/**
 * Navigator for the admin module screens.
 */
public class AdminNavigator {

    private final Stage stage;
    private final ApplicationContext context;
    private UserAccount currentUser;

    public AdminNavigator(Stage stage, ApplicationContext context) {
        this.stage = stage;
        this.context = context;
    }

    private Parent load(String fxml, Object controller) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/ca/senecollege/application/hrs/" + fxml));
            if (controller != null) {
                loader.setController(controller);
            }
            return loader.load();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load admin FXML: " + fxml, e);
        }
    }

    public void showReportsWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("admin_reports.fxml"));
            Parent root = loader.load();

            AdminReportController controller = loader.getController();
            controller.setNavigator(this);

            Stage stage = new Stage();
            stage.setTitle("Reports Dashboard");
            stage.setScene(new Scene(root, 1200, 700));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void showWaitlistDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("admin_9_waitlist_dashboard.fxml"));
            Parent root = loader.load();

            AdminWaitlistController controller = loader.getController();
            controller.setNavigator(this);

            showRoot(root, "Waitlist Management");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    private void showRoot(Parent root, String title) {
        if (stage.getScene() == null) {
            stage.setScene(new Scene(root));
        } else {
            stage.getScene().setRoot(root);
        }
        stage.setTitle(title);
        stage.centerOnScreen();
        stage.show();
    }

    public void showLogin() {
        AdminLoginController controller = new AdminLoginController(this, context.getAuthService());
        Parent root = load("admin_1_login.fxml", controller);
        showRoot(root, "Reza Inns - Admin Login");
    }

    public void showEditReservation(Reservation reservation) {
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("admin_4_edit_reservation.fxml"));
            Parent root = loader.load();
            AdminEditReservationController controller = loader.getController();
            controller.setContext(this, reservation);
            showRoot(root, "Edit Reservation");
            controller.setReservation(reservation);

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Failed to load Edit Reservation screen");
        }
    }




    public void showReservationManagement() {

        this.showReservationDashboard();
    }

    public void showReservationDashboard() {
        AdminReservationController controller =
                new AdminReservationController(this, context.getReservationService());
        Parent root = load("admin_2_manage_reservation.fxml", controller);
        showRoot(root, " Inns - Manage Reservations");
    }

    public void logout() {
        this.currentUser = null;
        showLogin();
    }

    public void showPaymentManagement(Reservation reservation) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("admin_5_payment_management.fxml"));
            Parent root = loader.load();

            PaymentManagementController controller = loader.getController();
            controller.setReservation(reservation);

            controller.setNavigator(this);

            showRoot(root, "Payment Management");

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Failed to load Payment Management screen");
        }
    }

    public void showFeedbackList() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("admin_feedback_list.fxml"));
            Parent root = loader.load();

            AdminFeedbackController controller = loader.getController();
            controller.setNavigator(this);   // REQUIRED

            showRoot(root, "Feedback Management");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }



    public void openFinalBilling(Reservation reservation) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("admin_6_final_bill.fxml"));
            Parent root = loader.load();

            // Correct controller type
            FinalBillController controller = loader.getController();
            controller.setReservation(reservation);

           // controller.setNavigator(this);

            showRoot(root, "Final Bill");

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }


    public void setCurrentUser(UserAccount user) {
        this.currentUser = user;
    }

    public UserAccount getCurrentUser() {
        return currentUser;
    }
}