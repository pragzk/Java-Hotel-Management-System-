package gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Booking;
import model.Room;
import service.HotelService;
import util.ValidationUtils;

import java.net.URL;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controller for the Booking tab to handle new bookings.
 */
public class BookingController implements Initializable {

    @FXML private TextField tfCustomerName;
    @FXML private TextField tfCustomerId;
    @FXML private ComboBox<String> cbAvailableRooms;
    @FXML private DatePicker dpCheckIn;
    @FXML private DatePicker dpCheckOut;
    @FXML private TextField tfCalculatedTotal;
    @FXML private Label lblStatus;

    @FXML private TableView<Booking> bookingTable;
    @FXML private TableColumn<Booking, String> colBookingId;
    @FXML private TableColumn<Booking, String> colCustomer;
    @FXML private TableColumn<Booking, String> colRoom;
    @FXML private TableColumn<Booking, String> colCheckIn;
    @FXML private TableColumn<Booking, String> colCheckOut;

    private HotelService service;
    private MainController mainController;
    private ObservableList<Booking> bookingData;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        bookingData = FXCollections.observableArrayList();

        colBookingId.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colRoom.setCellValueFactory(new PropertyValueFactory<>("roomId"));
        colCheckIn.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));
        colCheckOut.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));
        bookingTable.setItems(bookingData);

        // Listeners for auto-calculation
        dpCheckIn.valueProperty().addListener((obs, oldVal, newVal) -> updateCalculatedTotal());
        dpCheckOut.valueProperty().addListener((obs, oldVal, newVal) -> updateCalculatedTotal());
        cbAvailableRooms.valueProperty().addListener((obs, oldVal, newVal) -> updateCalculatedTotal());
    }

    public void setHotelService(HotelService hs) {
        this.service = hs;
    }
    
    public void setMainController(MainController mc) {
        this.mainController = mc;
    }

    private void updateCalculatedTotal() {
        if (service == null) return;
        
        LocalDate checkIn = dpCheckIn.getValue();
        LocalDate checkOut = dpCheckOut.getValue();
        String roomDisplay = cbAvailableRooms.getValue();
        
        if (ValidationUtils.isDateAfter(checkIn, checkOut) && roomDisplay != null && !roomDisplay.isEmpty()) {
            String roomId = roomDisplay.split("\\|")[0].trim();
            Room room = service.getRoomById(roomId);
            if (room != null) {
                int nights = (int) ChronoUnit.DAYS.between(checkIn, checkOut);
                double total = room.calculatePrice(nights); // Polymorphic call
                tfCalculatedTotal.setText(String.format("Rs. %.2f", total));
                return;
            }
        }
        
        tfCalculatedTotal.setText("");
    }

    @FXML
    private void handleBookRoom() {
        lblStatus.setText("");
        lblStatus.setStyle("-fx-text-fill: red;");

        String name = tfCustomerName.getText();
        String customerId = tfCustomerId.getText();
        String roomDisplay = cbAvailableRooms.getValue();
        LocalDate checkIn = dpCheckIn.getValue();
        LocalDate checkOut = dpCheckOut.getValue();

        if (!ValidationUtils.isNotEmpty(name) || !ValidationUtils.isNotEmpty(customerId)) {
            lblStatus.setText("Error: Customer details cannot be empty.");
            return;
        }

        if (roomDisplay == null || roomDisplay.isEmpty()) {
            lblStatus.setText("Error: Please select an available room.");
            return;
        }

        if (checkIn == null || checkOut == null) {
            lblStatus.setText("Error: Please select check-in and check-out dates.");
            return;
        }

        if (!ValidationUtils.isDateAfter(checkIn, checkOut)) {
            lblStatus.setText("Error: Check-out date must be after check-in date.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Booking");
        confirmation.setHeaderText("Create new booking?");
        confirmation.setContentText("Book " + roomDisplay + " for " + name + "?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                service.bookRoom(name, customerId, roomDisplay, checkIn, checkOut);
                if (mainController != null) {
                    mainController.refreshAll();
                } else {
                    refresh();
                }
                handleClear();
                lblStatus.setText("Success: Booking confirmed.");
                lblStatus.setStyle("-fx-text-fill: green;");
            } catch (Exception e) {
                lblStatus.setText("Error: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleClear() {
        tfCustomerName.clear();
        tfCustomerId.clear();
        cbAvailableRooms.getSelectionModel().clearSelection();
        dpCheckIn.setValue(null);
        dpCheckOut.setValue(null);
        tfCalculatedTotal.clear();
        lblStatus.setText("");
    }

    public void refresh() {
        if (service != null) {
            cbAvailableRooms.getItems().setAll(service.getAvailableRoomList());
            bookingData.setAll(service.getAllBookings());
        }
    }
}
