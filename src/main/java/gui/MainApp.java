package gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import service.BillingService;
import service.HotelService;

import java.io.File;
import java.net.URL;

/**
 * Main application entry point for the JavaFX Hotel Management System.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        try {
            // Ensure data directory exists
            new File("data").mkdirs();
            
            // Initialize services
            BillingService billingService = new BillingService();
            HotelService hotelService = new HotelService(billingService);

            // Load main view
            URL fxmlLocation = getClass().getResource("/view/MainView.fxml");
            if (fxmlLocation == null) {
                throw new IllegalStateException("Cannot find /view/MainView.fxml. Is it in src/main/resources/view/?");
            }
            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Parent root = loader.load();

            // Inject services into main controller
            MainController mc = loader.getController();
            mc.initServices(hotelService, billingService);
            mc.setStage(stage);

            // Setup scene
            root.setStyle("-fx-background-color: linear-gradient(from 0% 0% to 100% 100%, #0a0e27 0%, #1a1a4e 50%, #0d1b4b 100%);");
            
            Scene scene = new Scene(root, 960, 700);
            scene.setFill(javafx.scene.paint.Color.TRANSPARENT);
            
            URL cssLocation = getClass().getResource("/styles/styles.css");
            if (cssLocation != null) {
                scene.getStylesheets().add(cssLocation.toExternalForm());
            } else {
                System.err.println("Warning: Could not find /styles/styles.css");
            }

            stage.setTitle("Hotel Management System");
            stage.setScene(scene);
            stage.setMinWidth(860);
            stage.setMinHeight(620);
            stage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to start application: " + e.getMessage());
        }
    }

    public static void showToast(Stage stage, String message) {
        javafx.scene.control.Label toastLabel = new javafx.scene.control.Label(message);
        toastLabel.getStyleClass().add("toast-label");

        javafx.scene.layout.StackPane toastPane = new javafx.scene.layout.StackPane(toastLabel);
        toastPane.setPickOnBounds(false);
        toastLabel.setMouseTransparent(true);
        javafx.scene.layout.StackPane.setAlignment(toastLabel, javafx.geometry.Pos.BOTTOM_CENTER);
        javafx.scene.layout.StackPane.setMargin(toastLabel, new javafx.geometry.Insets(0, 0, 30, 0));

        // Get the root StackPane
        Scene scene = stage.getScene();
        if (scene != null && scene.getRoot() instanceof javafx.scene.layout.StackPane) {
            javafx.scene.layout.StackPane rootWrapper = (javafx.scene.layout.StackPane) scene.getRoot();
            rootWrapper.getChildren().add(toastPane);

            javafx.animation.FadeTransition fadeIn = new javafx.animation.FadeTransition(javafx.util.Duration.millis(300), toastPane);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);

            javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.millis(2000));

            javafx.animation.FadeTransition fadeOut = new javafx.animation.FadeTransition(javafx.util.Duration.millis(400), toastPane);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);

            javafx.animation.SequentialTransition sequentialTransition = new javafx.animation.SequentialTransition(fadeIn, pause, fadeOut);
            sequentialTransition.setOnFinished(e -> rootWrapper.getChildren().remove(toastPane));
            sequentialTransition.play();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
