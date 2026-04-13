package gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Bill;
import model.Booking;
import model.Room;
import service.HotelService;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controller for the Checkout tab. Handles generating bills for completed bookings.
 */
public class CheckoutController implements Initializable {

    @FXML private TableView<Booking> checkoutTable;
    @FXML private TableColumn<Booking, String> colBookingId;
    @FXML private TableColumn<Booking, String> colCustomer;
    @FXML private TableColumn<Booking, String> colRoom;
    @FXML private TableColumn<Booking, String> colCheckIn;
    @FXML private TableColumn<Booking, String> colCheckOut;

    @FXML private Label lblSummaryCustomer;
    @FXML private Label lblSummaryRoom;
    @FXML private Label lblSummaryNights;
    @FXML private Label lblSummaryTotal;
    
    @FXML private Button btnCheckout;
    @FXML private TextArea taInvoice;

    private HotelService service;
    private MainController mainController;
    private ObservableList<Booking> checkoutData;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        checkoutData = FXCollections.observableArrayList();

        colBookingId.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colRoom.setCellValueFactory(new PropertyValueFactory<>("roomId"));
        colCheckIn.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));
        colCheckOut.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));
        checkoutTable.setItems(checkoutData);

        btnCheckout.setDisable(true);

        checkoutTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                populateSummary(newSel);
                btnCheckout.setDisable(false);
            } else {
                clearSummary();
                btnCheckout.setDisable(true);
            }
        });
    }

    public void setHotelService(HotelService hs) {
        this.service = hs;
    }
    
    public void setMainController(MainController mc) {
        this.mainController = mc;
    }

    private void populateSummary(Booking b) {
        lblSummaryCustomer.setText(b.getCustomerName() + " (" + b.getCustomerId() + ")");
        lblSummaryRoom.setText(b.getRoomId() + " - " + b.getRoomType().displayName());
        lblSummaryNights.setText(b.getNights() + " night(s)");
        
        Room room = service.getRoomById(b.getRoomId());
        if (room != null) {
            double total = room.calculatePrice(b.getNights());
            lblSummaryTotal.setText(String.format("Rs. %.2f (pre-tax)", total));
        } else {
            lblSummaryTotal.setText("N/A");
        }
    }

    private void clearSummary() {
        lblSummaryCustomer.setText("-");
        lblSummaryRoom.setText("-");
        lblSummaryNights.setText("-");
        lblSummaryTotal.setText("-");
    }

    @FXML
    private void handleCheckout() {
        Booking selected = checkoutTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Checkout");
        confirmation.setHeaderText("Checkout Booking " + selected.getBookingId());
        confirmation.setContentText("Proceed with checkout and generate bill?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                Bill bill = service.checkoutRoom(selected.getBookingId());
                taInvoice.setText(bill.generateInvoice());
                
                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Checkout Success");
                info.setHeaderText("Bill Generated Successfully");
                info.setContentText("Bill ID: " + bill.getBillId() + "\nTotal: Rs. " + bill.getTotalAmount());
                info.showAndWait();

                if (mainController != null) {
                    mainController.refreshAll();
                } else {
                    refresh();
                }
                clearSummary();
            } catch (Exception e) {
                Alert error = new Alert(Alert.AlertType.ERROR);
                error.setTitle("Checkout Error");
                error.setHeaderText("Failed to checkout");
                error.setContentText(e.getMessage());
                error.showAndWait();
            }
        }
    }

    public void refresh() {
        if (service != null) {
            checkoutData.setAll(service.getAllBookings());
            checkoutTable.getSelectionModel().clearSelection();
        }
    }
}
