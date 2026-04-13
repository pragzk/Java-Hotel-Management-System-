package gui;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import service.BillingService;
import service.HotelService;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for the main application window, manages tab switching and service dependency injection.
 */
public class MainController implements Initializable {

    @FXML private TabPane mainTabPane;
    
    // Injected controllers via fx:id in fx:include
    @FXML private DashboardController dashboardController;
    @FXML private RoomController roomController;
    @FXML private BookingController bookingController;
    @FXML private CheckoutController checkoutController;
    @FXML private BillingController billingController;

    private HotelService hotelService;
    private BillingService billingService;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Add tab selection listener to refresh data lazily when a tab is selected
        mainTabPane.getSelectionModel().selectedItemProperty().addListener((observable, oldTab, newTab) -> {
            refreshCurrentTab(newTab);
        });
    }

    /**
     * Injects the application services into all child controllers.
     * @param hs HotelService instance
     * @param bs BillingService instance
     */
    public void initServices(HotelService hs, BillingService bs) {
        this.hotelService = hs;
        this.billingService = bs;

        if (dashboardController != null) dashboardController.setServices(hs, bs);
        if (roomController != null) roomController.setHotelService(hs);
        
        // Pass references appropriately
        if (bookingController != null) {
            bookingController.setHotelService(hs);
            bookingController.setMainController(this);
        }
        
        if (checkoutController != null) {
            checkoutController.setHotelService(hs);
            checkoutController.setMainController(this);
        }
        
        if (billingController != null) billingController.setBillingService(bs);

        // Initial refresh of dashboard (default active tab)
        if (dashboardController != null) dashboardController.refresh();
    }

    /**
     * Explicitly refreshes all tabs, useful after major actions like booking/checkout.
     */
    public void refreshAll() {
        if (dashboardController != null) dashboardController.refresh();
        if (roomController != null) roomController.refresh();
        if (bookingController != null) bookingController.refresh();
        if (checkoutController != null) checkoutController.refresh();
        if (billingController != null) billingController.refresh();
    }

    private void refreshCurrentTab(Tab tab) {
        if (tab == null) return;
        
        String tabText = tab.getText();
        switch (tabText) {
            case "Dashboard":
                if (dashboardController != null) dashboardController.refresh();
                break;
            case "Rooms":
                if (roomController != null) roomController.refresh();
                break;
            case "Booking":
                if (bookingController != null) bookingController.refresh();
                break;
            case "Checkout":
                if (checkoutController != null) checkoutController.refresh();
                break;
            case "Billing":
                if (billingController != null) billingController.refresh();
                break;
        }
    }
}
