package gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Bill;
import service.BillingService;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for the Billing tab, viewing generated bills and revenue.
 */
public class BillingController implements Initializable {

    @FXML private TableView<Bill> billTable;
    @FXML private TableColumn<Bill, String> colBillId;
    @FXML private TableColumn<Bill, String> colCustomer;
    @FXML private TableColumn<Bill, String> colRoom;
    @FXML private TableColumn<Bill, Integer> colNights;
    @FXML private TableColumn<Bill, Double> colTotal;
    @FXML private TableColumn<Bill, String> colDate;

    @FXML private TextArea taInvoice;
    @FXML private TextField tfSearchCustomer;
    
    @FXML private Label lblTotalRevenue;
    @FXML private Label lblBillCount;
    @FXML private Button btnPrintInvoice;

    private BillingService service;
    private ObservableList<Bill> billData;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        billData = FXCollections.observableArrayList();

        colBillId.setCellValueFactory(new PropertyValueFactory<>("billId"));
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colRoom.setCellValueFactory(new PropertyValueFactory<>("roomId"));
        colNights.setCellValueFactory(new PropertyValueFactory<>("nights"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("billDate"));
        
        billTable.setItems(billData);

        billTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                taInvoice.setText(newSel.generateInvoice());
                btnPrintInvoice.setDisable(false);
            } else {
                taInvoice.clear();
                btnPrintInvoice.setDisable(true);
            }
        });
        
        btnPrintInvoice.setDisable(true);

        tfSearchCustomer.textProperty().addListener((obs, oldVal, newVal) -> {
            filterBills(newVal);
        });
    }

    public void setBillingService(BillingService bs) {
        this.service = bs;
    }

    @FXML
    private void handlePrintInvoice() {
        Bill selected = billTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Print Invoice");
        alert.setHeaderText("Invoice " + selected.getBillId());
        
        TextArea area = new TextArea(selected.generateInvoice());
        area.setEditable(false);
        area.setWrapText(true);
        area.setStyle("-fx-font-family: monospace;");
        area.setPrefWidth(500);
        area.setPrefHeight(450);

        alert.getDialogPane().setContent(area);
        alert.showAndWait();
    }

    public void refresh() {
        if (service != null) {
            billData.setAll(service.getAllBills());
            filterBills(tfSearchCustomer.getText());
            
            lblTotalRevenue.setText(String.format("Total Revenue: Rs. %.2f", service.getTotalRevenue()));
            lblBillCount.setText(String.format("Total Bills: %d", service.getTotalBillCount()));
        }
    }

    private void filterBills(String query) {
        if (service != null) {
            billData.setAll(service.getBillsByCustomer(query));
        }
    }
}
