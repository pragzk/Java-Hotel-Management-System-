package gui;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Booking;
import service.BillingService;
import service.HotelService;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for the Dashboard tab, displaying overview statistics.
 */
public class DashboardController implements Initializable {

    @FXML private Label lblTotalRooms;
    @FXML private Label lblAvailableRooms;
    @FXML private Label lblBookedRooms;
    @FXML private Label lblRevenue;
    @FXML private Label lblOccupancyPercent;
    
    @FXML private ProgressBar occupancyBar;
    
    @FXML private TableView<Booking> dashboardTable;
    @FXML private TableColumn<Booking, String> colDashBookingId;
    @FXML private TableColumn<Booking, String> colDashCustomer;
    @FXML private TableColumn<Booking, String> colDashRoom;
    @FXML private TableColumn<Booking, String> colDashCheckIn;
    @FXML private TableColumn<Booking, String> colDashCheckOut;

    private HotelService hotelService;
    private BillingService billingService;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colDashBookingId.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        colDashCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colDashRoom.setCellValueFactory(new PropertyValueFactory<>("roomId"));
        colDashCheckIn.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));
        colDashCheckOut.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));
    }

    /**
     * Sets the services needed by this controller.
     * @param hs HotelService
     * @param bs BillingService
     */
    public void setServices(HotelService hs, BillingService bs) {
        this.hotelService = hs;
        this.billingService = bs;
    }

    /**
     * Refreshes dashboard statistics and table.
     */
    public void refresh() {
        if (hotelService == null || billingService == null) return;

        int total = hotelService.getTotalRooms();
        int booked = hotelService.getBookedCount();
        int available = hotelService.getAvailableCount();

        lblTotalRooms.setText(String.valueOf(total));
        lblAvailableRooms.setText(String.valueOf(available));
        lblBookedRooms.setText(String.valueOf(booked));
        
        lblRevenue.setText(String.format("Rs. %.2f", billingService.getTotalRevenue()));

        double occupancyRate = total > 0 ? (double) booked / total : 0.0;
        occupancyBar.setProgress(occupancyRate);
        lblOccupancyPercent.setText(String.format("%.1f %%", occupancyRate * 100));

        dashboardTable.setItems(FXCollections.observableList(hotelService.getAllBookings()));
    }
}
