package ca.senecollege.application.hrs;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX entry point for the kiosk module.
 */
public class KioskApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        ApplicationContext context = ApplicationContext.getInstance();
        KioskNavigator navigator = new KioskNavigator(primaryStage, context);
        navigator.showIntro();
    }

    public static void main(String[] args) {
        launch(args);
    }
}