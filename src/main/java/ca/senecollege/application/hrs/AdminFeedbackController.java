package ca.senecollege.application.hrs;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class AdminFeedbackController {

    AdminNavigator navigator;

    @FXML private TableView<Feedback> tblFeedback;
    @FXML private TableColumn<Feedback, String> colDate;
    @FXML private TableColumn<Feedback, String> colGuest;
    @FXML private TableColumn<Feedback, Number> colRating;
    @FXML private TableColumn<Feedback, String> colSentiment;
    @FXML private TableColumn<Feedback, String> colComments;

    @FXML private Button btnClose;

    private final FeedbackService feedbackService = new FeedbackService();

    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    private void initialize() {

        colDate.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getSubmittedAt() != null
                                ? cell.getValue().getSubmittedAt().format(fmt)
                                : ""
                ));

        colGuest.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getReservation() != null
                                ? cell.getValue().getReservation().getGuestName()
                                : ""
                ));

        colRating.setCellValueFactory(cell ->
                new SimpleIntegerProperty(cell.getValue().getRating()));

        colSentiment.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getSentiment()));

        colComments.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getComments() != null
                                ? cell.getValue().getComments()
                                : ""
                ));

        loadFeedback();

        btnClose.setOnAction(e -> {
            navigator.showReservationManagement();
        });
    }

    public void setNavigator(AdminNavigator navigator) {
        this.navigator = navigator;
    }

    private void loadFeedback() {
        List<Feedback> list = feedbackService.findAll();
        tblFeedback.setItems(FXCollections.observableArrayList(list));
    }
}
