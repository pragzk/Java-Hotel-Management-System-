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

            // Setup scene
            Scene scene = new Scene(root, 960, 700);
            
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

    public static void main(String[] args) {
        launch(args);
    }
}
