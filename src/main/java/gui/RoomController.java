package gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.DeluxeRoom;
import model.Room;
import model.RoomType;
import model.StandardRoom;
import service.HotelService;
import util.ValidationUtils;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

/**
 * Controller for managing rooms (adding and viewing).
 */
public class RoomController implements Initializable {

    @FXML private TextField tfRoomId;
    @FXML private TextField tfPrice;
    @FXML private TextField tfAmenities;
    @FXML private ComboBox<String> cbRoomType;
    @FXML private Label lblStatus;
    
    @FXML private TextField tfSearch;

    @FXML private TableView<Room> roomTable;
    @FXML private TableColumn<Room, String> colRoomId;
    @FXML private TableColumn<Room, RoomType> colRoomType;
    @FXML private TableColumn<Room, Double> colPrice;
    @FXML private TableColumn<Room, Boolean> colStatus;

    private HotelService service;
    private ObservableList<Room> roomData;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        roomData = FXCollections.observableArrayList();
        
        // Initialize ComboBox
        for (RoomType rt : RoomType.values()) {
            cbRoomType.getItems().add(rt.displayName());
        }
        cbRoomType.getSelectionModel().selectFirst();
        
        // Toggle amenities visibility based on room type
        cbRoomType.valueProperty().addListener((obs, oldVal, newVal) -> {
            tfAmenities.setVisible("Deluxe".equalsIgnoreCase(newVal) || "Suite".equalsIgnoreCase(newVal));
        });
        tfAmenities.setVisible(false); // Initially standard

        // Table setup
        colRoomId.setCellValueFactory(new PropertyValueFactory<>("roomId"));
        colRoomType.setCellValueFactory(new PropertyValueFactory<>("roomType"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("pricePerNight"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("available"));

        // Custom cell rendering for status
        colStatus.setCellFactory(column -> new TableCell<Room, Boolean>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item ? "Available" : "Booked");
                    setStyle(item ? "-fx-text-fill: green; -fx-font-weight: bold;" : "-fx-text-fill: red; -fx-font-weight: bold;");
                }
            }
        });

        roomTable.setItems(roomData);

        // Search listener
        tfSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            filterRooms(newValue);
        });
    }

    public void setHotelService(HotelService hs) {
        this.service = hs;
    }

    @FXML
    private void handleAddRoom() {
        lblStatus.setText("");
        lblStatus.setStyle("-fx-text-fill: red;");

        String id = tfRoomId.getText();
        String priceStr = tfPrice.getText();
        String typeStr = cbRoomType.getValue();

        if (!ValidationUtils.isValidRoomId(id)) {
            lblStatus.setText("Error: Invalid or empty Room ID.");
            return;
        }

        if (!ValidationUtils.isPositiveDouble(priceStr)) {
            lblStatus.setText("Error: Price must be a positive number.");
            return;
        }

        double price = Double.parseDouble(priceStr);
        Room room;

        if ("Deluxe".equalsIgnoreCase(typeStr) || "Suite".equalsIgnoreCase(typeStr)) {
            String amenities = tfAmenities.getText();
            room = new DeluxeRoom(id, price, amenities != null ? amenities : "");
        } else {
            room = new StandardRoom(id, price);
        }

        try {
            service.addRoom(room);
            refresh();
            handleClear();
            lblStatus.setText("Success: Room added.");
            lblStatus.setStyle("-fx-text-fill: green;");
        } catch (IllegalArgumentException e) {
            lblStatus.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        tfRoomId.clear();
        tfPrice.clear();
        tfAmenities.clear();
        cbRoomType.getSelectionModel().selectFirst();
        lblStatus.setText("");
    }

    public void refresh() {
        if (service != null) {
            roomData.setAll(service.getAllRooms());
            filterRooms(tfSearch.getText());
        }
    }

    private void filterRooms(String query) {
        if (query == null || query.trim().isEmpty()) {
            roomTable.setItems(roomData);
        } else {
            String lowerQuery = query.toLowerCase();
            List<Room> filteredList = roomData.stream()
                .filter(r -> r.getRoomId().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
            roomTable.setItems(FXCollections.observableArrayList(filteredList));
        }
    }
}
