package ca.senecollege.application.hrs;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;

import java.time.LocalDateTime;
import java.util.List;

public class KioskFeedbackController {

    // Search
    @FXML private TextField txtPhone;
    @FXML private Button btnFind;
    @FXML private Label lblGuestName;

    // Rating
    @FXML private ToggleButton btnStar1;
    @FXML private ToggleButton btnStar2;
    @FXML private ToggleButton btnStar3;
    @FXML private ToggleButton btnStar4;
    @FXML private ToggleButton btnStar5;

    @FXML private TextArea txtComments;

    @FXML private Button btnSubmit;
    @FXML private Button btnBack;
    @FXML private Label lblStatus;

    private final ReservationService reservationService = new ReservationService();
    private final FeedbackService feedbackService = new FeedbackService();

    private Reservation foundReservation;
    private KioskNavigator navigator; // optional, injected later

    private ToggleGroup starGroup;

    @FXML
    private void initialize() {
        // Group the star buttons so only one is selected
        starGroup = new ToggleGroup();
        btnStar1.setToggleGroup(starGroup);
        btnStar2.setToggleGroup(starGroup);
        btnStar3.setToggleGroup(starGroup);
        btnStar4.setToggleGroup(starGroup);
        btnStar5.setToggleGroup(starGroup);

        btnFind.setOnAction(e -> searchReservation());
        btnSubmit.setOnAction(e -> submitFeedback());
        btnBack.setOnAction(e -> goBack());
    }

    public void setNavigator(KioskNavigator navigator) {
        this.navigator = navigator;
    }

    // ------------------------------------------------------------
    // Search reservation by phone
    // ------------------------------------------------------------
    private void searchReservation() {
        String phone = txtPhone.getText();
        if (phone == null || phone.isBlank()) {
            lblStatus.setText("Please enter your phone number.");
            return;
        }

        List<Reservation> matches = reservationService.search(null, phone, null, null, null);

        if (matches.isEmpty()) {
            foundReservation = null;
            lblGuestName.setText("-");
            lblStatus.setText("No reservation found for this phone number.");
        } else {
            // Take the most recent one
            foundReservation = matches.get(0);
            lblGuestName.setText(foundReservation.getGuestName());
            lblStatus.setText("Reservation found. Please rate your stay.");
        }
    }

    // ------------------------------------------------------------
    // Submit feedback
    // ------------------------------------------------------------
    private void submitFeedback() {
        if (foundReservation == null) {
            lblStatus.setText("Please find your reservation first.");
            return;
        }

        int rating = getSelectedRating();
        if (rating == 0) {
            lblStatus.setText("Please select a rating (1-5).");
            return;
        }

        String comments = txtComments.getText();
        if (comments == null) comments = "";

        Feedback fb = new Feedback();
        fb.setReservation(foundReservation);          // guest_id = reservation.id
        fb.setRating(rating);
        fb.setComments(comments);
        fb.setSubmittedAt(LocalDateTime.now());

        // sentiment: simple mapping based on stars
        fb.setSentiment(computeSentiment(rating));

        feedbackService.save(fb);

        lblStatus.setText("Thank you for your feedback!");
        clearForm();
    }

    private int getSelectedRating() {
        Toggle selected = starGroup.getSelectedToggle();
        if (selected == null) return 0;
        if (selected == btnStar1) return 1;
        if (selected == btnStar2) return 2;
        if (selected == btnStar3) return 3;
        if (selected == btnStar4) return 4;
        if (selected == btnStar5) return 5;
        return 0;
    }

    private String computeSentiment(int rating) {
        if (rating >= 4) return "Positive";
        if (rating == 3) return "Neutral";
        return "Negative";
    }

    private void clearForm() {
        txtPhone.clear();
        lblGuestName.setText("-");
        starGroup.selectToggle(null);
        txtComments.clear();
    }

    private void goBack() {
        if (navigator != null) {
            navigator.showIntro();
        }
    }
}
