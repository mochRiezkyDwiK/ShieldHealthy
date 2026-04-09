package com.shieldhealthy.controller;

import com.shieldhealthy.config.SessionManager;
import com.shieldhealthy.config.StageManager;
import com.shieldhealthy.model.Appointment;
import com.shieldhealthy.model.Doctor;
import com.shieldhealthy.service.AppointmentService;
import com.shieldhealthy.service.DoctorService;
import com.shieldhealthy.service.PaymentService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class AppointmentController {

    @FXML private TableView<Appointment> appointmentsTable;
    @FXML private TableColumn<Appointment, String> queueColumn;
    @FXML private TableColumn<Appointment, String> doctorColumn;
    @FXML private TableColumn<Appointment, String> dateColumn;
    @FXML private TableColumn<Appointment, String> timeColumn;
    @FXML private TableColumn<Appointment, String> statusColumn;
    @FXML private TableColumn<Appointment, String> estimatedTimeColumn;
    @FXML private ComboBox<Doctor> doctorComboBox;
    @FXML private DatePicker appointmentDatePicker;
    @FXML private TextArea notesArea;
    @FXML private Label infoLabel;

    @Autowired private AppointmentService appointmentService;
    @Autowired private DoctorService doctorService;
    @Autowired private PaymentService paymentService;
    @Autowired private SessionManager sessionManager;
    @Autowired private StageManager stageManager;

    @FXML
    public void initialize() {
        setupTableColumns();
        loadDoctors();
        loadAppointments();
    }

    private void setupTableColumns() {
        queueColumn.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getQueueNumber())));
        doctorColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getDoctor().toString()));
        dateColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getAppointmentDate() != null
                        ? data.getValue().getAppointmentDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        : ""));
        timeColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getAppointmentTime() != null
                        ? data.getValue().getAppointmentTime().toString()
                        : ""));
        statusColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getStatus().name()));
        estimatedTimeColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getEstimatedTime() != null
                        ? data.getValue().getEstimatedTime().toString()
                        : ""));
    }

    private void loadDoctors() {
        List<Doctor> doctors = doctorService.getAllAvailableDoctors();
        doctorComboBox.setItems(FXCollections.observableArrayList(doctors));
    }

    private void loadAppointments() {
        List<Appointment> appointments = appointmentService.getPatientAppointments(sessionManager.getCurrentUser());
        appointmentsTable.setItems(FXCollections.observableArrayList(appointments));
    }

    @FXML
    public void handleBookAppointment() {
        Doctor selectedDoctor = doctorComboBox.getValue();
        LocalDate selectedDate = appointmentDatePicker.getValue();
        String notes = notesArea.getText();

        if (selectedDoctor == null || selectedDate == null) {
            infoLabel.setText("Please select a doctor and date.");
            return;
        }

        if (selectedDate.isBefore(LocalDate.now())) {
            infoLabel.setText("Please select a future date.");
            return;
        }

        try {
            Appointment appointment = appointmentService.bookAppointment(
                    sessionManager.getCurrentUser(),
                    selectedDoctor.getId(),
                    selectedDate,
                    notes
            );
            paymentService.createPaymentForAppointment(appointment.getId());
            infoLabel.setStyle("-fx-text-fill: #28a745;");
            infoLabel.setText("Appointment booked! Queue #" + appointment.getQueueNumber() + ", Est. time: " + appointment.getEstimatedTime());
            loadAppointments();
            notesArea.clear();
        } catch (Exception e) {
            infoLabel.setStyle("-fx-text-fill: #dc3545;");
            infoLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void handleCancelAppointment() {
        Appointment selected = appointmentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            infoLabel.setText("Please select an appointment to cancel.");
            return;
        }
        try {
            appointmentService.cancelAppointment(selected.getId(), sessionManager.getCurrentUser());
            infoLabel.setStyle("-fx-text-fill: #28a745;");
            infoLabel.setText("Appointment cancelled.");
            loadAppointments();
        } catch (Exception e) {
            infoLabel.setStyle("-fx-text-fill: #dc3545;");
            infoLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void handleBack() {
        stageManager.switchScene("dashboard");
    }
}
