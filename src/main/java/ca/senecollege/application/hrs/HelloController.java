package ca.senecollege.application.hrs;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressBar;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.layout.BorderPane;

/**
 * Controller for kiosk_0_intro.fxml.
 */
public class HelloController {

    @FXML
    private BorderPane rootPane;

    @FXML
    private MediaView mediaView;

    @FXML
    private Button btnNext, btnAdmin;

    @FXML
    private ProgressBar progressBar;

    @FXML private Button btnFeedback;

    private KioskNavigator navigator;
    private MediaPlayer mediaPlayer;


    public void setNavigator(KioskNavigator navigator) {
        this.navigator = navigator;
    }

    @FXML
    private void initialize() {
        if (progressBar != null) {
            progressBar.setProgress(0.2);
        }
        if (btnNext != null) {
            btnNext.setOnAction(e -> {
                if (navigator != null) {
                    navigator.showGuestCount();
                }
            });
        }


       btnAdmin.setOnAction(e -> navigator.viewAdmin());   // example
       // btnRules.setOnAction(e -> navigator.showRules());

        // NEW
        btnFeedback.setOnAction(e -> navigator.showFeedback());
    }

    @FXML
    private void playVideo() {
        // Optional: attach a real media file in the future.
        if (mediaView != null && mediaPlayer != null) {
            mediaPlayer.play();
        }
    }

    @FXML
    private void pauseVideo() {
        if (mediaPlayer != null) {
            mediaPlayer.pause();
        }
    }

    @FXML
    private void stopVideo() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }
    }
}