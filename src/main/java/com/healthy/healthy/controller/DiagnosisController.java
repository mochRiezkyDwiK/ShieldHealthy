package com.healthy.healthy.controller;

import com.healthy.healthy.model.Appointment;
import com.healthy.healthy.model.User;
import com.healthy.healthy.model.UserSession;
import com.healthy.healthy.repository.AppointmentRepository;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * ✅ DiagnosisController - Constructor Injection (recommended by SonarQube)
 * Menampilkan riwayat diagnosa/konsultasi pasien yang sudah selesai (DONE)
 */
@Component
public class DiagnosisController {
    
    // ============= Repository (Constructor Injection) =============
    private final AppointmentRepository appointmentRepository;
    
    // ============= FXML Components =============
    @FXML private TableView<Appointment> tableDiagnosis;
    @FXML private TableColumn<Appointment, String> colTanggal;
    @FXML private TableColumn<Appointment, String> colDokter;
    @FXML private TableColumn<Appointment, String> colDiagnosa;
    @FXML private TableColumn<Appointment, String> colStatus;
    @FXML private Label lblStatus;
    
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");
    
    // ============= Constructor Injection =============
    public DiagnosisController(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }
    
    @FXML
    public void initialize() {
        // Gunakan Platform.runLater untuk memastikan UI sudah sepenuhnya ter-render
        Platform.runLater(() -> {
            System.out.println("✓ DiagnosisController initialized and UI is ready");
            
            try {
                // ✅ Validasi semua komponen yang penting
                if (tableDiagnosis != null && colTanggal != null && lblStatus != null) {
                    setupTableColumns();
                    loadDoneAppointments();
                } else {
                    System.err.println("⚠ Some FXML components are NULL. Check fx:id in FXML!");
                    if (lblStatus != null) {
                        lblStatus.setText("⚠ Error: UI components tidak lengkap");
                    }
                }
            } catch (Exception e) {
                handleException("Error saat inisialisasi", e);
            }
        });
    }
    
    private void setupTableColumns() {
        // Kolom Tanggal - Format yang lebih cantik
        colTanggal.setCellValueFactory(cellData -> {
            var date = cellData.getValue().getTanggalJanji();
            return new SimpleStringProperty(date != null ? date.format(DATE_FORMAT) : "-");
        });
        
        // Menggunakan PropertyValueFactory untuk string sederhana
        colDokter.setCellValueFactory(new PropertyValueFactory<>("namaDokter"));
        
        // Di database kamu 'keluhan' menyimpan data awal, pastikan ini sesuai
        colDiagnosa.setCellValueFactory(new PropertyValueFactory<>("keluhan"));
        
        // Kolom Status - Ambil String dari Enum
        colStatus.setCellValueFactory(cellData -> {
            var status = cellData.getValue().getStatus();
            return new SimpleStringProperty(status != null ? status.name() : "-");
        });
    }
    
    private void loadDoneAppointments() {
        User currentUser = UserSession.getUser();
        
        if (currentUser == null) {
            lblStatus.setText("⚠ Sesi berakhir. Silakan login kembali.");
            lblStatus.setStyle("-fx-text-fill: #EF4444;"); // Beri warna merah untuk error
            return;
        }

        try {
            // ✅ Memanggil method convenience dari AppointmentRepository
            // Method ini menggunakan findAppointmentsByStatus dengan status = DONE
            List<Appointment> doneAppointments = appointmentRepository.findDoneAppointmentsByPasien(currentUser);
            
            tableDiagnosis.getItems().clear();
            if (doneAppointments != null) {
                tableDiagnosis.getItems().addAll(doneAppointments);
            }
            
            updateStatusLabel(doneAppointments);
            
        } catch (Exception e) {
            handleException("Gagal memuat riwayat", e);
        }
    }
    
    private void updateStatusLabel(List<Appointment> appointments) {
        if (appointments == null || appointments.isEmpty()) {
            lblStatus.setText("Belum ada riwayat diagnosa.");
            lblStatus.setStyle("-fx-text-fill: #64748B;");
        } else {
            lblStatus.setText("✓ Menampilkan " + appointments.size() + " riwayat diagnosa");
            lblStatus.setStyle("-fx-text-fill: #10B981;"); // Warna hijau sukses
        }
    }

    private void handleException(String message, Exception e) {
        System.err.println("✗ " + message + ": " + e.getMessage());
        e.printStackTrace();
        if (lblStatus != null) {
            lblStatus.setText("⚠ " + message);
        }
    }
    
    public void refreshData() {
        loadDoneAppointments();
    }
}