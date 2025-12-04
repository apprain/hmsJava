package ca.senecollege.application.hrs;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Navigator for the kiosk self-service flow.
 */
public class KioskNavigator {

    private final Stage stage;
    private final ApplicationContext context;
    private final BookingService bookingService;


    public KioskNavigator(Stage stage, ApplicationContext context) {
        this.stage = stage;
        this.context = context;
        this.bookingService = context.getBookingService();
    }

    private Parent load(String fxml, Object controller, boolean hasFxControllerInFxml) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/ca/senecollege/application/hrs/" + fxml));
            if (!hasFxControllerInFxml && controller != null) {
                loader.setController(controller);
            }
            Parent root = loader.load();

            // For the intro screen, the fx:controller is HelloController, so we inject the navigator here.
            if (hasFxControllerInFxml) {
                Object c = loader.getController();
                if (c instanceof HelloController hello) {
                    hello.setNavigator(this);
                }
            }

            return root;
        } catch (IOException e) {
            throw new RuntimeException("Failed to load kiosk FXML: " + fxml, e);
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

    public ApplicationContext getContext() {
        return context;
    }

    public void showIntro() {
        Parent root = load("kiosk_0_intro.fxml", null, true);
        showRoot(root, "Star Inns - Welcome");
    }

    public void showGuestCount() {
        GuestCountController controller =
                new GuestCountController(this, context.getBookingState(), bookingService);
        Parent root = load("kiosk_1_book_guest_count.fxml", controller, false);
        showRoot(root, "Reza Inns - Guest Count");
    }

    public void showFeedback() {
        loadAndShow("kiosk_6_feedback.fxml", (loader) -> {
            KioskFeedbackController c = loader.getController();
            c.setNavigator(this);
        });
    }

    private void loadAndShow(String fxml, java.util.function.Consumer<FXMLLoader> afterLoad) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = loader.load();

            if (afterLoad != null) {
                afterLoad.accept(loader);
            }

            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewAdmin() {
        try {
            ApplicationContext context = ApplicationContext.getInstance();
            AdminNavigator navigator = new AdminNavigator(stage, context);
            navigator.showLogin();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showDates() {
        BookingDatesController controller =
                new BookingDatesController(this, context.getBookingState(), bookingService);
        Parent root = load("kiosk_2_book_dates.fxml", controller, false);
        showRoot(root, "Reza Inns - Dates");
    }

    public void showAddOns() {
        AddOnsController controller =
                new AddOnsController(this, context.getBookingState(), bookingService);
        Parent root = load("kiosk_3_book_addons.fxml", controller, false);
        showRoot(root, "Reza Inns - Add-ons");
    }

    public void showGuestDetails() {
        GuestDetailsController controller =
                new GuestDetailsController(this, context.getBookingState());//, bookingService);
        Parent root = load("kiosk_4_bookingdetails.fxml", controller, false);
        showRoot(root, "Reza Inns - Guest Details");
    }

    public void showRoomSelection() {
        RoomSelectionController controller =
                new RoomSelectionController(this, context.getBookingState());//, bookingService);
        Parent root = load("kiosk_5_roomselection.fxml", controller, false);
        showRoot(root, "Reza Inns - Room Selection");
    }

    public void showConfirmation() {
        ConfirmationController controller =
                new ConfirmationController(this, context.getBookingState(), bookingService);
        Parent root = load("kiosk_6_confirmation_done.fxml", controller, false);
        showRoot(root, "Reza Inns - Confirmation");
    }



}