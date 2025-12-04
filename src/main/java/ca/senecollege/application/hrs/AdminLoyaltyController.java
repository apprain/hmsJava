package ca.senecollege.application.hrs;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class AdminLoyaltyController {

    @FXML private TableView<Loyalty> tableLoyalty;
    @FXML private TableColumn<Loyalty, String> colName;
    @FXML private TableColumn<Loyalty, String> colPhone;
    @FXML private TableColumn<Loyalty, Number> colPoints;
    @FXML private TableColumn<Loyalty, Object> colLast;

    @FXML private TextField txtSearchPhone;
    @FXML private TextField txtRedeemPoints;

    @FXML private Button btnSearch;
    @FXML private Button btnRedeem;
    @FXML private Button btnClose;

    private LoyaltyService loyaltyService;

    public void initialize() {
        loyaltyService = new LoyaltyService(new JpaLoyaltyRepository());

        colName.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getGuestName()));
        colPhone.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getPhone()));
        colPoints.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getTotalPoints()));
        colLast.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getLastActivityDate()));

        refreshTable();

        btnSearch.setOnAction(e -> search());
        btnRedeem.setOnAction(e -> redeemPoints());
        btnClose.setOnAction(e -> ((Stage) btnClose.getScene().getWindow()).close());
    }

    private void refreshTable() {
        tableLoyalty.getItems().setAll(loyaltyService.listAll());
    }

    private void search() {
        String phone = txtSearchPhone.getText().trim();
        if (phone.isEmpty()) { refreshTable(); return; }

        Loyalty l = loyaltyService.findByPhone(phone);

        tableLoyalty.getItems().clear();
        if (l != null) tableLoyalty.getItems().add(l);
    }

    private void redeemPoints() {
        Loyalty selected = tableLoyalty.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Please select a guest.");
            return;
        }

        int points;
        try {
            points = Integer.parseInt(txtRedeemPoints.getText());
        } catch (Exception ex) {
            showAlert("Invalid points.");
            return;
        }

        boolean ok = loyaltyService.redeemPoints(selected.getPhone(), points);

        if (!ok) showAlert("Not enough points.");
        else refreshTable();
    }

    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setTitle("Info");
        a.setContentText(msg);
        a.showAndWait();
    }
}
