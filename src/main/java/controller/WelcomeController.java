package controller;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.IOException;

public class WelcomeController {

    @FXML
    private StackPane rootPane;

    @FXML
    private VBox welcomeContainer;

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label subtitleLabel;

    @FXML
    private Button enterButton;

    @FXML
    private Button exitButton;

    @FXML
    private Circle decorativeCircle1;

    @FXML
    private Circle decorativeCircle2;

    private ImageView backgroundView;
    private String[] welcomeMessages = {
            "Welcome to 🍽️",
            "Welcome to 🍽️ NROU'S",
            "Welcome to 🍽️ NROU'S 👩‍🍳",
            "NROU'S 👩‍🍳 FLAVORS",
            "FLAVORS RESTAURANT",
            "🍽️ NROU'S FLAVORS 👩‍🍳"
    };

    private int currentMessageIndex = 0;
    private Timeline slideshowTimeline;

    public void initialize() {
        loadBackgroundImage();
        setupAnimations();
        setupButtonEffects();
        startWelcomeSlideshow();

        // Add listener for stage resize to update background
        rootPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.windowProperty().addListener((obs2, oldWindow, newWindow) -> {
                    if (newWindow instanceof Stage) {
                        Stage stage = (Stage) newWindow;
                        stage.widthProperty().addListener((w, old, newW) -> updateBackgroundSize());
                        stage.heightProperty().addListener((h, old, newH) -> updateBackgroundSize());
                    }
                });
            }
        });
    }

    private void updateBackgroundSize() {
        if (backgroundView != null && rootPane.getScene() != null) {
            double width = rootPane.getScene().getWidth();
            double height = rootPane.getScene().getHeight();
            backgroundView.setFitWidth(width);
            backgroundView.setFitHeight(height);
        }
    }

    private void loadBackgroundImage() {
        try {
            String imageUrl = "https://chalet-adrien.com/wp-content/uploads/2021/01/dejeunerTerrasse1920_1093-1.jpg";
            Image backgroundImage = new Image(imageUrl, true);
            backgroundView = new ImageView(backgroundImage);

            backgroundView.setPreserveRatio(false);
            backgroundView.setOpacity(0.7);
            backgroundView.setMouseTransparent(true);

            // Add listener for when image is loaded
            backgroundImage.progressProperty().addListener((obs, old, newVal) -> {
                if (newVal.doubleValue() == 1.0) {
                    updateBackgroundSize();
                }
            });

            rootPane.getChildren().add(0, backgroundView);
            backgroundView.toBack();

            System.out.println("✅ Welcome background loaded");
        } catch (Exception e) {
            System.out.println("❌ Failed to load welcome background: " + e.getMessage());
        }
    }

    private void startWelcomeSlideshow() {
        slideshowTimeline = new Timeline(
                new KeyFrame(Duration.seconds(0), e -> updateWelcomeMessage()),
                new KeyFrame(Duration.seconds(2.5), e -> nextMessage())
        );
        slideshowTimeline.setCycleCount(Timeline.INDEFINITE);
        slideshowTimeline.play();
    }

    private void updateWelcomeMessage() {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(500), welcomeLabel);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> {
            welcomeLabel.setText(welcomeMessages[currentMessageIndex]);
            FadeTransition fadeIn = new FadeTransition(Duration.millis(500), welcomeLabel);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            fadeIn.play();
        });
        fadeOut.play();
    }

    private void nextMessage() {
        currentMessageIndex = (currentMessageIndex + 1) % welcomeMessages.length;
        updateWelcomeMessage();
    }

    private void setupAnimations() {
        FadeTransition fadeTransition = new FadeTransition(Duration.seconds(2), welcomeContainer);
        fadeTransition.setFromValue(0);
        fadeTransition.setToValue(1);
        fadeTransition.play();

        PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
        pause.setOnFinished(e -> {
            subtitleLabel.setOpacity(0);
            subtitleLabel.setText("FLAVORS RESTAURANT");
            FadeTransition fadeSubtitle = new FadeTransition(Duration.seconds(1.5), subtitleLabel);
            fadeSubtitle.setFromValue(0);
            fadeSubtitle.setToValue(1);
            fadeSubtitle.play();
        });
        pause.play();

        RotateTransition rotate1 = new RotateTransition(Duration.seconds(20), decorativeCircle1);
        rotate1.setByAngle(360);
        rotate1.setCycleCount(Animation.INDEFINITE);
        rotate1.setInterpolator(Interpolator.LINEAR);
        rotate1.play();

        RotateTransition rotate2 = new RotateTransition(Duration.seconds(15), decorativeCircle2);
        rotate2.setByAngle(-360);
        rotate2.setCycleCount(Animation.INDEFINITE);
        rotate2.setInterpolator(Interpolator.LINEAR);
        rotate2.play();

        ScaleTransition pulse = new ScaleTransition(Duration.seconds(1), enterButton);
        pulse.setToX(1.1);
        pulse.setToY(1.1);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.play();
    }

    private void setupButtonEffects() {
        enterButton.setOnMouseEntered(e -> {
            enterButton.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold; -fx-padding: 15 50; -fx-background-radius: 30; -fx-cursor: hand;");
            enterButton.setScaleX(1.05);
            enterButton.setScaleY(1.05);
        });

        enterButton.setOnMouseExited(e -> {
            enterButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold; -fx-padding: 15 50; -fx-background-radius: 30; -fx-cursor: hand;");
            enterButton.setScaleX(1.0);
            enterButton.setScaleY(1.0);
        });

        exitButton.setOnMouseEntered(e -> {
            exitButton.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-padding: 10 30; -fx-background-radius: 25; -fx-cursor: hand;");
            exitButton.setScaleX(1.05);
            exitButton.setScaleY(1.05);
        });

        exitButton.setOnMouseExited(e -> {
            exitButton.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-padding: 10 30; -fx-background-radius: 25; -fx-cursor: hand;");
            exitButton.setScaleX(1.0);
            exitButton.setScaleY(1.0);
        });
    }

    @FXML
    private void goToLogin() {
        if (slideshowTimeline != null) {
            slideshowTimeline.stop();
        }

        FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.5), rootPane);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> {
            try {
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/login.fxml"));
                Parent root = fxmlLoader.load();
                Scene scene = new Scene(root, 700, 500);
                Stage stage = (Stage) welcomeLabel.getScene().getWindow();

                // Make login screen resizable too
                stage.setMinWidth(500);
                stage.setMinHeight(400);
                stage.setResizable(true);

                stage.setScene(scene);
                stage.setTitle("Login - 🍽️ NROU'S FLAVORS RESTAURANT 👩‍🍳");
                stage.centerOnScreen();

                root.setOpacity(0);
                FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.5), root);
                fadeIn.setFromValue(0);
                fadeIn.setToValue(1);
                fadeIn.play();

            } catch (IOException ex) {
                ex.printStackTrace();
                showError("Error loading login screen: " + ex.getMessage());
            }
        });
        fadeOut.play();
    }

    @FXML
    private void handleExit() {
        if (slideshowTimeline != null) {
            slideshowTimeline.stop();
        }

        ScaleTransition scaleTransition = new ScaleTransition(Duration.seconds(0.3), rootPane);
        scaleTransition.setToX(0);
        scaleTransition.setToY(0);

        FadeTransition fadeTransition = new FadeTransition(Duration.seconds(0.3), rootPane);
        fadeTransition.setToValue(0);

        ParallelTransition parallelTransition = new ParallelTransition(scaleTransition, fadeTransition);
        parallelTransition.setOnFinished(e -> System.exit(0));
        parallelTransition.play();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}