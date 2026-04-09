package com.shieldhealthy.controller;

import com.shieldhealthy.config.SessionManager;
import com.shieldhealthy.config.StageManager;
import com.shieldhealthy.model.Payment;
import com.shieldhealthy.service.PaymentService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Component
public class PaymentController {

    @FXML private TableView<Payment> paymentTable;
    @FXML private TableColumn<Payment, String> appointmentDateColumn;
    @FXML private TableColumn<Payment, String> doctorColumn;
    @FXML private TableColumn<Payment, String> amountColumn;
    @FXML private TableColumn<Payment, String> statusColumn;
    @FXML private TableColumn<Payment, String> methodColumn;
    @FXML private TableColumn<Payment, String> receiptColumn;
    @FXML private Label infoLabel;

    @Autowired private PaymentService paymentService;
    @Autowired private SessionManager sessionManager;
    @Autowired private StageManager stageManager;

    @FXML
    public void initialize() {
        setupTableColumns();
        loadPayments();
    }

    private void setupTableColumns() {
        appointmentDateColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getAppointment().getAppointmentDate() != null
                        ? data.getValue().getAppointment().getAppointmentDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        : ""));
        doctorColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getAppointment().getDoctor().toString()));
        amountColumn.setCellValueFactory(data ->
                new SimpleStringProperty("Rp " + data.getValue().getAmount().toPlainString()));
        statusColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getStatus().name()));
        methodColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getPaymentMethod() != null ? data.getValue().getPaymentMethod() : "-"));
        receiptColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getReceiptNumber() != null ? data.getValue().getReceiptNumber() : "-"));
    }

    private void loadPayments() {
        List<Payment> payments = paymentService.getPatientPayments(sessionManager.getCurrentUser());
        paymentTable.setItems(FXCollections.observableArrayList(payments));
    }

    @FXML
    public void handleConfirmPayment() {
        Payment selected = paymentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            infoLabel.setText("Please select a payment to confirm.");
            return;
        }
        if (selected.getStatus().name().equals("PAID")) {
            infoLabel.setText("This payment is already paid.");
            return;
        }

        List<String> methods = List.of("Cash", "Credit Card", "Debit Card", "Transfer", "QRIS");
        ChoiceDialog<String> dialog = new ChoiceDialog<>("Cash", methods);
        dialog.setTitle("Payment Method");
        dialog.setHeaderText("Select Payment Method");
        dialog.setContentText("Method:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(method -> {
            try {
                Payment confirmed = paymentService.confirmPayment(selected.getId(), method);
                infoLabel.setStyle("-fx-text-fill: #28a745;");
                infoLabel.setText("Payment confirmed! Receipt #: " + confirmed.getReceiptNumber());
                loadPayments();
            } catch (Exception e) {
                infoLabel.setStyle("-fx-text-fill: #dc3545;");
                infoLabel.setText("Error: " + e.getMessage());
            }
        });
    }

    @FXML
    public void handleBack() {
        stageManager.switchScene("dashboard");
    }
}
