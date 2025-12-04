package ca.senecollege.application.hrs;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Separate launcher for the admin desktop module.
 */
public class AdminApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        ApplicationContext context = ApplicationContext.getInstance();
        AdminNavigator navigator = new AdminNavigator(primaryStage, context);
        navigator.showLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}