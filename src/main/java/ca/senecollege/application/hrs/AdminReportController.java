package ca.senecollege.application.hrs;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.FileWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AdminReportController {

    @FXML private DatePicker revFrom, revTo;
    @FXML private ChoiceBox<String> revMethod;
    @FXML private TextField revNotes;

    @FXML private DatePicker occFrom, occTo;
    @FXML private ChoiceBox<String> occRoomType;

    @FXML private ChoiceBox<String> fbSentiment;
    @FXML private TextField fbRating;

    @FXML private Button btnClose;
    @FXML private Button btnExportRevenue, btnExportOccupancy, btnExportFeedback;

    private final RevenueReportService revenueService = new RevenueReportService();
    private final OccupancyReportService occupancyService = new OccupancyReportService();
    private final FeedbackReportService feedbackService = new FeedbackReportService();

    AdminNavigator navigator;

    @FXML
    private void initialize() {

        btnClose.setOnAction(e -> ((Button)e.getSource()).getScene().getWindow().hide());

        btnExportRevenue.setOnAction(e -> exportRevenue());
        btnExportOccupancy.setOnAction(e -> exportOccupancy());
        btnExportFeedback.setOnAction(e -> exportFeedback());

        revMethod.setItems(FXCollections.observableArrayList(
                "ALL", "CARD", "CASH", "LOYALTY"
        ));

        occRoomType.setItems(FXCollections.observableArrayList(
                "ALL", "SINGLE", "DOUBLE", "DELUXE", "SUITE"
        ));

        fbSentiment.setItems(FXCollections.observableArrayList(
                "ALL", "POSITIVE", "NEUTRAL", "NEGATIVE"
        ));

    }

    // ----------------- EXPORT REVENUE ------------------
    private void exportRevenue() {
        LocalDate from = revFrom.getValue();
        LocalDate to = revTo.getValue();

        String method = revMethod.getValue();
        if (method == null) method = "ALL";

        String notes = revNotes.getText();

        List<Object[]> rows = revenueService.getRevenue(from, to, method, notes);

        // Convert to List<String[]>
        List<String[]> csvRows = new ArrayList<>();

        csvRows.add(new String[]{"ID", "Amount", "Method", "Notes", "ReservationID", "Timestamp"});

        for (Object[] r : rows) {
            csvRows.add(new String[]{
                    String.valueOf(r[0]),
                    String.valueOf(r[1]),
                    String.valueOf(r[2]),
                    String.valueOf(r[3]),
                    String.valueOf(r[4]),
                    String.valueOf(r[5])
            });
        }

        saveCSV(csvRows, "revenue_report.csv");
    }

    // ----------------- EXPORT OCCUPANCY ------------------
    private void exportOccupancy() {
        LocalDate from = occFrom.getValue();
        LocalDate to = occTo.getValue();

        String roomType = occRoomType.getValue();
        if (roomType == null) roomType = "ALL";

        List<Reservation> list = occupancyService.getOccupancy(from, to, roomType);

        List<String[]> csvRows = new ArrayList<>();
        csvRows.add(new String[]{"ID","Guest","Phone","RoomType","From","To","Status","TotalAmount"});

        for (Reservation r : list) {
            csvRows.add(new String[]{
                    String.valueOf(r.getId()),
                    r.getGuestName(),
                    r.getPhone(),
                    r.getRoomType().name(),
                    String.valueOf(r.getCheckIn()),
                    String.valueOf(r.getCheckOut()),
                    r.getStatus().name(),
                    String.valueOf(r.getTotalAmount())
            });
        }

        saveCSV(csvRows, "occupancy_report.csv");
    }

    // ----------------- EXPORT FEEDBACK ------------------
    private void exportFeedback() {

        String sentiment = fbSentiment.getValue();
        if (sentiment == null) sentiment = "ALL";

        Integer rating = null;
        try {
            if (!fbRating.getText().isBlank())
                rating = Integer.parseInt(fbRating.getText());
        } catch (Exception ex) {
            rating = null;
        }

        List<Feedback> list = feedbackService.getFeedback(sentiment, rating);

        List<String[]> csvRows = new ArrayList<>();
        csvRows.add(new String[]{"ID","Comments","Rating","Sentiment","Date"});

        for (Feedback f : list) {
            csvRows.add(new String[]{
                    String.valueOf(f.getId()),
                    f.getComments(),
                    String.valueOf(f.getRating()),
                    f.getSentiment(),
                    String.valueOf(f.getSubmittedAt())
            });
        }

        saveCSV(csvRows, "feedback_report.csv");
    }



    public void setNavigator(AdminNavigator navigator) {
        this.navigator = navigator;
    }

    // ------------------- CSV SAVE UTILITY -------------------
    private void saveCSV(List<String[]> rows, String defaultName) {

        try {
            FileChooser fc = new FileChooser();
            fc.setInitialFileName(defaultName);
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));

            var file = fc.showSaveDialog(null);
            if (file == null) return;

            FileWriter fw = new FileWriter(file);

            for (String[] r : rows) {
                fw.write(String.join(",", r));
                fw.write("\n");
            }

            fw.close();

            new Alert(Alert.AlertType.INFORMATION, "Report saved:\n" + file.getAbsolutePath()).show();

        } catch (Exception ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to export report.").show();
        }
    }
}
