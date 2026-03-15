package controller;

import model.User;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.*;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class LoginController {

    @FXML
    private StackPane rootPane;

    @FXML
    private GridPane loginGrid;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private Button loginButton;

    @FXML
    private Button registerButton;

    @FXML
    private Button exitButton;

    @FXML
    private Label welcomeBackLabel;

    @FXML
    private VBox registerPane;

    @FXML
    private TextField regUsernameField;

    @FXML
    private PasswordField regPasswordField;

    @FXML
    private PasswordField regConfirmPasswordField;

    @FXML
    private TextField regEmailField;

    @FXML
    private TextField regPhoneField;

    @FXML
    private ComboBox<String> regRoleCombo;

    @FXML
    private Label regErrorLabel;

    @FXML
    private Button submitRegisterButton;

    @FXML
    private Button backToLoginButton;

    private Map<String, User> userDatabase = new HashMap<>();
    private static final String USER_FILE = "users.txt";

    public void initialize() {
        System.out.println("🚀 LoginController.initialize() started");

        loadBackgroundImage();
        loadUsers();
        setupAnimations();
        setupButtonEffects();
        setupRoleCombo();
        registerPane.setVisible(false);
        registerPane.setManaged(false);

        System.out.println("✅ LoginController.initialize() completed");
    }

    private void loadBackgroundImage() {
        try {
            String imageUrl = "https://chalet-adrien.com/wp-content/uploads/2021/01/dejeunerTerrasse1920_1093-1.jpg";

            Image backgroundImage = new Image(imageUrl, true);
            ImageView backgroundView = new ImageView(backgroundImage);

            double width = 800;
            double height = 600;
            if (rootPane.getScene() != null) {
                width = rootPane.getScene().getWidth();
                height = rootPane.getScene().getHeight();
            }

            backgroundView.setFitWidth(width);
            backgroundView.setFitHeight(height);
            backgroundView.setPreserveRatio(false);
            backgroundView.setOpacity(0.5);
            backgroundView.setMouseTransparent(true);

            rootPane.getChildren().add(0, backgroundView);
            backgroundView.toBack();

            System.out.println("✅ Login background loaded");
        } catch (Exception e) {
            System.out.println("❌ Failed to load login background: " + e.getMessage());
        }
    }

    private void setupRoleCombo() {
        regRoleCombo.getItems().addAll("Staff", "Manager", "Admin");
        regRoleCombo.setValue("Staff");
    }

    private void loadUsers() {
        try (BufferedReader reader = new BufferedReader(new FileReader(USER_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 6) {
                    User user = new User(
                            parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]
                    );
                    userDatabase.put(parts[0], user);
                }
            }
            System.out.println("✅ Loaded " + userDatabase.size() + " users from " + USER_FILE);
        } catch (FileNotFoundException e) {
            System.out.println("📝 No users file found. Creating default admin user.");
            User defaultAdmin = new User("admin", "1234", "admin@restaurant.com", "555-0123", "Admin",
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            userDatabase.put("admin", defaultAdmin);
            saveUsers();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveUsers() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USER_FILE))) {
            for (User user : userDatabase.values()) {
                writer.println(user.toFileString());
            }
            System.out.println("✅ Saved " + userDatabase.size() + " users to " + USER_FILE);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setupAnimations() {
        FadeTransition fadeTransition = new FadeTransition(Duration.seconds(1), rootPane);
        fadeTransition.setFromValue(0);
        fadeTransition.setToValue(1);
        fadeTransition.play();

        TranslateTransition slideTransition = new TranslateTransition(Duration.seconds(0.8), loginGrid);
        slideTransition.setFromY(-50);
        slideTransition.setToY(0);
        slideTransition.setInterpolator(Interpolator.EASE_OUT);
        slideTransition.play();

        Timeline pulseTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(welcomeBackLabel.textFillProperty(), Color.web("#3498db"))),
                new KeyFrame(Duration.seconds(1), new KeyValue(welcomeBackLabel.textFillProperty(), Color.web("#e74c3c"))),
                new KeyFrame(Duration.seconds(2), new KeyValue(welcomeBackLabel.textFillProperty(), Color.web("#3498db")))
        );
        pulseTimeline.setCycleCount(Animation.INDEFINITE);
        pulseTimeline.play();
    }

    private void setupButtonEffects() {
        loginButton.setOnMouseEntered(e -> {
            loginButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 12 25; -fx-background-radius: 25; -fx-cursor: hand;");
            loginButton.setScaleX(1.05);
            loginButton.setScaleY(1.05);
        });

        loginButton.setOnMouseExited(e -> {
            loginButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 12 25; -fx-background-radius: 25; -fx-cursor: hand;");
            loginButton.setScaleX(1.0);
            loginButton.setScaleY(1.0);
        });

        registerButton.setOnMouseEntered(e -> {
            registerButton.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 12 25; -fx-background-radius: 25; -fx-cursor: hand;");
            registerButton.setScaleX(1.05);
            registerButton.setScaleY(1.05);
        });

        registerButton.setOnMouseExited(e -> {
            registerButton.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 12 25; -fx-background-radius: 25; -fx-cursor: hand;");
            registerButton.setScaleX(1.0);
            registerButton.setScaleY(1.0);
        });

        exitButton.setOnMouseEntered(e -> {
            exitButton.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 12 25; -fx-background-radius: 25; -fx-cursor: hand;");
            exitButton.setScaleX(1.05);
            exitButton.setScaleY(1.05);
        });

        exitButton.setOnMouseExited(e -> {
            exitButton.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 12 25; -fx-background-radius: 25; -fx-cursor: hand;");
            exitButton.setScaleX(1.0);
            exitButton.setScaleY(1.0);
        });
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("⚠ Please enter both username and password");
            errorLabel.setStyle("-fx-text-fill: #e74c3c;");
            ShakeTransition shake = new ShakeTransition(loginGrid);
            shake.play();
            return;
        }

        User user = userDatabase.get(username);
        if (user != null && user.getPassword().equals(password)) {
            ScaleTransition scaleTransition = new ScaleTransition(Duration.seconds(0.3), loginButton);
            scaleTransition.setToX(1.2);
            scaleTransition.setToY(1.2);
            scaleTransition.setAutoReverse(true);
            scaleTransition.setCycleCount(2);
            scaleTransition.setOnFinished(e -> {
                loadRestaurantSystem(user);
            });
            scaleTransition.play();
        } else {
            errorLabel.setText("⚠ Invalid username or password");
            errorLabel.setStyle("-fx-text-fill: #e74c3c;");
            ShakeTransition shake = new ShakeTransition(loginGrid);
            shake.play();
            passwordField.clear();
        }
    }

    @FXML
    private void showRegister() {
        TranslateTransition slideOut = new TranslateTransition(Duration.seconds(0.5), loginGrid);
        slideOut.setToX(-500);
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.5), loginGrid);
        fadeOut.setToValue(0);
        ParallelTransition hideLogin = new ParallelTransition(slideOut, fadeOut);
        hideLogin.setOnFinished(e -> {
            loginGrid.setVisible(false);
            loginGrid.setManaged(false);
            registerPane.setVisible(true);
            registerPane.setManaged(true);
            registerPane.setOpacity(0);
            registerPane.setTranslateX(500);
            TranslateTransition slideIn = new TranslateTransition(Duration.seconds(0.5), registerPane);
            slideIn.setToX(0);
            FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.5), registerPane);
            fadeIn.setToValue(1);
            ParallelTransition showRegister = new ParallelTransition(slideIn, fadeIn);
            showRegister.play();
        });
        hideLogin.play();
    }

    @FXML
    private void handleRegister() {
        String username = regUsernameField.getText();
        String password = regPasswordField.getText();
        String confirmPassword = regConfirmPasswordField.getText();
        String email = regEmailField.getText();
        String phone = regPhoneField.getText();
        String role = regRoleCombo.getValue();

        if (username.isEmpty() || password.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            regErrorLabel.setText("⚠ All fields are required");
            regErrorLabel.setStyle("-fx-text-fill: #e74c3c;");
            return;
        }

        if (!password.equals(confirmPassword)) {
            regErrorLabel.setText("⚠ Passwords do not match");
            regErrorLabel.setStyle("-fx-text-fill: #e74c3c;");
            return;
        }

        if (password.length() < 4) {
            regErrorLabel.setText("⚠ Password must be at least 4 characters");
            regErrorLabel.setStyle("-fx-text-fill: #e74c3c;");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            regErrorLabel.setText("⚠ Invalid email format");
            regErrorLabel.setStyle("-fx-text-fill: #e74c3c;");
            return;
        }

        if (userDatabase.containsKey(username)) {
            regErrorLabel.setText("⚠ Username already exists");
            regErrorLabel.setStyle("-fx-text-fill: #e74c3c;");
            return;
        }

        String registeredDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        User newUser = new User(username, password, email, phone, role, registeredDate);
        userDatabase.put(username, newUser);
        saveUsers();

        regErrorLabel.setText("✓ Registration successful! Please login.");
        regErrorLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");

        regUsernameField.clear();
        regPasswordField.clear();
        regConfirmPasswordField.clear();
        regEmailField.clear();
        regPhoneField.clear();
        regRoleCombo.setValue("Staff");

        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(e -> backToLogin());
        pause.play();
    }

    @FXML
    private void backToLogin() {
        TranslateTransition slideOut = new TranslateTransition(Duration.seconds(0.5), registerPane);
        slideOut.setToX(500);
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.5), registerPane);
        fadeOut.setToValue(0);
        ParallelTransition hideRegister = new ParallelTransition(slideOut, fadeOut);
        hideRegister.setOnFinished(e -> {
            registerPane.setVisible(false);
            registerPane.setManaged(false);
            loginGrid.setVisible(true);
            loginGrid.setManaged(true);
            loginGrid.setOpacity(0);
            loginGrid.setTranslateX(-500);
            TranslateTransition slideIn = new TranslateTransition(Duration.seconds(0.5), loginGrid);
            slideIn.setToX(0);
            FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.5), loginGrid);
            fadeIn.setToValue(1);
            ParallelTransition showLogin = new ParallelTransition(slideIn, fadeIn);
            showLogin.play();
            usernameField.clear();
            passwordField.clear();
            errorLabel.setText("");
        });
        hideRegister.play();
    }

    @FXML
    private void handleExit() {
        ScaleTransition scaleTransition = new ScaleTransition(Duration.seconds(0.3), rootPane);
        scaleTransition.setToX(0);
        scaleTransition.setToY(0);
        FadeTransition fadeTransition = new FadeTransition(Duration.seconds(0.3), rootPane);
        fadeTransition.setToValue(0);
        RotateTransition rotateTransition = new RotateTransition(Duration.seconds(0.3), rootPane);
        rotateTransition.setByAngle(90);
        ParallelTransition parallelTransition = new ParallelTransition(scaleTransition, fadeTransition, rotateTransition);
        parallelTransition.setOnFinished(e -> System.exit(0));
        parallelTransition.play();
    }

    // FIXED: This is the corrected method with proper error handling
    private void loadRestaurantSystem(User user) {
        try {
            System.out.println("🔍 Attempting to load restaurant.fxml...");

            // Check if resource exists
            URL fxmlUrl = getClass().getResource("/restaurant.fxml");
            System.out.println("restaurant.fxml URL: " + fxmlUrl);

            if (fxmlUrl == null) {
                System.err.println("❌ ERROR: restaurant.fxml not found in resources!");
                errorLabel.setText("Error: restaurant.fxml not found. Check that file exists in resources folder.");
                return;
            }

            FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);
            Parent root = fxmlLoader.load();
            System.out.println("✅ FXML loaded successfully");

            RestaurantController controller = fxmlLoader.getController();
            System.out.println("✅ Controller obtained: " + controller);

            if (controller == null) {
                System.err.println("❌ ERROR: Controller is null!");
                errorLabel.setText("Error: Restaurant controller could not be created.");
                return;
            }

            controller.setCurrentUser(user);
            System.out.println("✅ User set in controller");

            Scene scene = new Scene(root, 1300, 800);
            Stage stage = (Stage) usernameField.getScene().getWindow();

            // Smooth transition
            FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.3), stage.getScene().getRoot());
            fadeOut.setToValue(0);
            fadeOut.setOnFinished(e -> {
                stage.setScene(scene);
                stage.setTitle("NROU'S FLAVORS RESTAURANT - Welcome " + user.getUsername() + " (" + user.getRole() + ")");
                stage.setMaximized(true);
                root.setOpacity(0);
                FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.5), root);
                fadeIn.setToValue(1);
                fadeIn.play();
                System.out.println("✅ Scene transition complete");
            });
            fadeOut.play();

        } catch (IOException e) {
            System.err.println("❌ IOException loading restaurant system:");
            e.printStackTrace();
            errorLabel.setText("Error loading restaurant system: " + e.getMessage());

            // Show detailed error in console
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            System.err.println(sw.toString());

        } catch (Exception e) {
            System.err.println("❌ Unexpected error:");
            e.printStackTrace();
            errorLabel.setText("Unexpected error: " + e.getMessage());
        }
    }

    // ShakeTransition inner class
    private class ShakeTransition extends Transition {
        private final Node node;
        private double startX;

        public ShakeTransition(Node node) {
            this.node = node;
            setCycleDuration(Duration.millis(500));
            setInterpolator(Interpolator.EASE_BOTH);
            startX = node.getTranslateX();
        }

        @Override
        protected void interpolate(double frac) {
            if (frac < 0.2) {
                node.setTranslateX(startX + 10);
            } else if (frac < 0.4) {
                node.setTranslateX(startX - 10);
            } else if (frac < 0.6) {
                node.setTranslateX(startX + 5);
            } else if (frac < 0.8) {
                node.setTranslateX(startX - 5);
            } else {
                node.setTranslateX(startX);
            }
        }
    }
}