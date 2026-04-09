package com.healthy.healthy.controller;

import com.healthy.healthy.model.Appointment;
import com.healthy.healthy.model.User;
import com.healthy.healthy.model.UserSession;
import com.healthy.healthy.repository.AppointmentRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * DiagnosisController mengelola tampilan riwayat diagnosa/riwayat medis
 * Menampilkan daftar appointment yang sudah selesai (status = DONE) untuk user yang login
 */
@Component
public class DiagnosisController {
    
    // ============= FXML Components =============
    @FXML private TableView<Appointment> tableDiagnosis;
    @FXML private TableColumn<Appointment, String> colTanggal;
    @FXML private TableColumn<Appointment, String> colDokter;
    @FXML private TableColumn<Appointment, String> colDiagnosa;
    @FXML private TableColumn<Appointment, String> colStatus;
    
    @FXML private Label lblStatus;
    
    // ============= Repository (Dependency Injection) =============
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");
    
    /**
     * Initialize method - dipanggil otomatis saat FXML dimuat
     * Setup TableView columns dan load data riwayat diagnosa
     */
    @FXML
    public void initialize() {
        System.out.println("✓ DiagnosisController initialized");
        
        try {
            // ============= SETUP TABLE COLUMNS =============
            setupTableColumns();
            
            // ============= LOAD DATA =============
            loadDoneAppointments();
            
            System.out.println("✓ Diagnosis data sudah dimuat");
            
        } catch (Exception e) {
            System.err.println("✗ Error saat initialize DiagnosisController: " + e.getMessage());
            e.printStackTrace();
            lblStatus.setText("⚠ Terjadi kesalahan saat memuat data");
        }
    }
    
    /**
     * Setup PropertyValueFactory untuk setiap kolom di TableView
     * 
     * Kolom yang ditampilkan:
     * - Tanggal: Tanggal janji temu (format: dd-MMM-yyyy HH:mm)
     * - Nama Dokter: Nama dokter yang menangani
     * - Keluhan / Hasil Diagnosa: Keluhan pasien yang dicatat dan hasil diagnosa
     * - Status: Status appointment (DONE)
     */
    private void setupTableColumns() {
        // Kolom Tanggal (convert dari LocalDateTime ke String dengan format)
        colTanggal.setCellValueFactory(cellData -> {
            String tanggal = cellData.getValue().getTanggalJanji() != null ?
                cellData.getValue().getTanggalJanji().format(DATE_FORMAT) : "-";
            return new javafx.beans.property.SimpleStringProperty(tanggal);
        });
        
        // Kolom Dokter (langsung dari property)
        colDokter.setCellValueFactory(new PropertyValueFactory<>("namaDokter"));
        
        // Kolom Diagnosa (langsung dari property keluhan)
        colDiagnosa.setCellValueFactory(new PropertyValueFactory<>("keluhan"));
        
        // Kolom Status (convert dari Enum ke String)
        colStatus.setCellValueFactory(cellData -> {
            String status = cellData.getValue().getStatus() != null ?
                cellData.getValue().getStatus().toString() : "-";
            return new javafx.beans.property.SimpleStringProperty(status);
        });
    }
    
    /**
     * Load semua appointment dengan status DONE untuk user yang login
     * 
     * Langkah:
     * 1. Ambil user yang sedang login dari UserSession.getUser()
     * 2. Query database untuk mencari appointment dengan status = 'DONE'
     * 3. Populate TableView dengan data
     * 4. Update status label
     */
    private void loadDoneAppointments() {
        try {
            // ============= AMBIL USER YANG LOGIN =============
            User currentUser = UserSession.getUser();
            
            System.out.println("\n=== DEBUG: Loading Diagnosis Data ===");
            
            if (currentUser == null) {
                lblStatus.setText("⚠ User belum login. Silakan login terlebih dahulu!");
                System.out.println("User: NULL");
                System.out.println("==================================\n");
                return;
            }
            
            System.out.println("User: " + currentUser.getFullName());
            System.out.println("User ID: " + currentUser.getId());
            
            // ============= QUERY DATABASE =============
            // Cari semua appointment yang sudah DONE untuk pasien ini
            List<Appointment> doneAppointments = 
                appointmentRepository.findDoneAppointmentsByPasien(currentUser);
            
            System.out.println("Diagnosis found: " + doneAppointments.size());
            System.out.println("==================================\n");
            
            // ============= POPULATE TABLE =============
            tableDiagnosis.getItems().clear();
            tableDiagnosis.getItems().addAll(doneAppointments);
            
            // ============= UPDATE STATUS LABEL =============
            updateStatusLabel(doneAppointments);
            
        } catch (Exception e) {
            System.err.println("✗ Error saat load done appointments: " + e.getMessage());
            e.printStackTrace();
            lblStatus.setText("⚠ Terjadi kesalahan saat memuat data riwayat diagnosa");
        }
    }
    
    /**
     * Update label status berdasarkan jumlah data riwayat diagnosa
     * 
     * @param appointments List appointment yang sudah loaded
     */
    private void updateStatusLabel(List<Appointment> appointments) {
        if (appointments == null || appointments.isEmpty()) {
            lblStatus.setText("Belum ada riwayat diagnosa. Melakukan booking dokter terlebih dahulu.");
        } else {
            lblStatus.setText("✓ Menampilkan " + appointments.size() + " riwayat diagnosa");
        }
    }
    
    /**
     * Method untuk refresh data riwayat diagnosa
     * Bisa dipanggil dari parent class jika ada update dari view lain
     */
    public void refreshData() {
        System.out.println("🔄 Refreshing diagnosis data...");
        loadDoneAppointments();
    }
}
