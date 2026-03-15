package controller;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/welcome.fxml"));

        // Create scene with minimum dimensions
        Scene scene = new Scene(root, 1200, 800);

        // Set minimum window size to prevent content from getting too squished
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);

        // Allow resizing
        primaryStage.setResizable(true);

        primaryStage.setTitle("🍽️ NROU'S FLAVORS RESTAURANT 🍽️");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}