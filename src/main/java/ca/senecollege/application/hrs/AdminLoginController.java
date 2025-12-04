package ca.senecollege.application.hrs;

import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * Controller for admin_1_login.fxml.
 */
public class AdminLoginController {

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblFeedback;

    @FXML
    private Label lblStatus;

    @FXML
    private Button btnLogin,btnKiosk;

    private final AdminNavigator navigator;

    private final AuthService authService;

    public AdminLoginController(AdminNavigator navigator, AuthService authService) {
        this.navigator = navigator;
        this.authService = authService;
    }

    @FXML
    private void initialize() {
        if (lblStatus != null) {
            lblStatus.setText("");
        }
        if (lblFeedback != null) {
            lblFeedback.setText("Enter your admin credentials to access Reza Inns back office.");
        }
        if (btnLogin != null) {
            btnLogin.setOnAction(e -> onLogin());
        }



    }


    private void onLogin() {
        String username = txtUsername != null ? txtUsername.getText().trim() : "";
        String password = txtPassword != null ? txtPassword.getText() : "";

        if (username.isEmpty() || password.isEmpty()) {
            if (lblStatus != null) {
                lblStatus.setText("Username and password are required.");
            }
            return;
        }

        Optional<UserAccount> user = authService.authenticate(username, password);
        if (user.isPresent()) {
            navigator.setCurrentUser(user.get());
            if (lblStatus != null) {
                lblStatus.setText("Welcome, " + user.get().getUsername() + " (" + user.get().getRole() + ")");
            }
            navigator.showReservationDashboard();
        } else {
            if (lblStatus != null) {
                lblStatus.setText("Invalid username or password.");
            }
        }
    }
}