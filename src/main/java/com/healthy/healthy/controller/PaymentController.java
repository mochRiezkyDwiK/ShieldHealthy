package com.healthy.healthy.controller;

import com.healthy.healthy.model.Appointment;
import com.healthy.healthy.model.PaymentStatus;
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
 * PaymentController mengelola tampilan pembayaran dan pengecekan payment status
 * Menampilkan daftar appointment yang belum dibayar (UNPAID) untuk user yang login
 */
@Component
public class PaymentController {
    
    // ============= FXML Components =============
    @FXML private TableView<Appointment> tablePayment;
    @FXML private TableColumn<Appointment, String> colTanggal;
    @FXML private TableColumn<Appointment, String> colDokter;
    @FXML private TableColumn<Appointment, String> colBiaya;
    @FXML private TableColumn<Appointment, String> colStatus;
    @FXML private TableColumn<Appointment, Void> colAksi;
    
    @FXML private Label lblTotalTagihan;
    @FXML private Label lblKeterangan;
    
    // ============= Repository (Dependency Injection) =============
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");
    
    /**
     * Initialize method - dipanggil otomatis saat FXML dimuat
     * Setup TableView columns dan load data pembayaran belum lunas
     */
    @FXML
    public void initialize() {
        System.out.println("✓ PaymentController initialized");
        
        try {
            // ============= SETUP TABLE COLUMNS =============
            setupTableColumns();
            
            // ============= LOAD DATA =============
            loadUnpaidAppointments();
            
            System.out.println("✓ Payment data sudah dimuat");
            
        } catch (Exception e) {
            System.err.println("✗ Error saat initialize PaymentController: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Setup PropertyValueFactory untuk setiap kolom di TableView
     */
    private void setupTableColumns() {
        // Kolom Tanggal
        colTanggal.setCellValueFactory(cellData -> {
            String tanggal = cellData.getValue().getTanggalJanji() != null ?
                cellData.getValue().getTanggalJanji().format(DATE_FORMAT) : "-";
            return new javafx.beans.property.SimpleStringProperty(tanggal);
        });
        
        // Kolom Dokter
        colDokter.setCellValueFactory(new PropertyValueFactory<>("namaDokter"));
        
        // Kolom Biaya (format currency)
        colBiaya.setCellValueFactory(cellData -> {
            Double biaya = cellData.getValue().getBiaya();
            String biayaStr = biaya != null ? formatCurrency(biaya) : "Rp 0";
            return new javafx.beans.property.SimpleStringProperty(biayaStr);
        });
        
        // Kolom Status
        colStatus.setCellValueFactory(cellData -> {
            String status = cellData.getValue().getPaymentStatus() != null ?
                cellData.getValue().getPaymentStatus().toString() : "UNPAID";
            return new javafx.beans.property.SimpleStringProperty(status);
        });
        
        // Kolom Aksi (Bayar Button)
        setupActionColumn();
    }
    
    /**
     * Setup kolom aksi dengan button "Bayar"
     */
    private void setupActionColumn() {
        colAksi.setCellFactory(param -> new TableCell<Appointment, Void>() {
            private final Button btnBayar = new Button("Bayar");
            
            {
                btnBayar.setStyle("-fx-background-color: #10B981; -fx-text-fill: white; -fx-padding: 5 15;");
                btnBayar.setOnAction(event -> {
                    Appointment appointment = getTableView().getItems().get(getIndex());
                    handlePaymentButtonClick(appointment);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnBayar);
            }
        });
    }
    
    /**
     * Load semua appointment dengan payment status UNPAID untuk user yang login
     * 
     * Langkah:
     * 1. Ambil user yang sedang login dari UserSession
     * 2. Query database untuk mencari appointment dengan paymentStatus = UNPAID
     * 3. Populate TableView dengan data
     * 4. Hitung total tagihan
     */
    private void loadUnpaidAppointments() {
        try {
            // Ambil user yang sedang login
            User currentUser = UserSession.getUser();
            
            if (currentUser == null) {
                lblKeterangan.setText("User belum login. Silakan login terlebih dahulu!");
                return;
            }
            
            // Query database untuk appointment UNPAID
            List<Appointment> unpaidAppointments = 
                appointmentRepository.findUnpaidAppointmentsByPasien(currentUser);
            
            System.out.println("✓ Ditemukan " + unpaidAppointments.size() + " pembayaran belum lunas");
            
            // Clear dan populate TableView
            tablePayment.getItems().clear();
            tablePayment.getItems().addAll(unpaidAppointments);
            
            // Update total tagihan dan keterangan
            updateSummary(unpaidAppointments);
            
        } catch (Exception e) {
            System.err.println("✗ Error saat load unpaid appointments: " + e.getMessage());
            e.printStackTrace();
            lblKeterangan.setText("Terjadi kesalahan saat memuat data pembayaran");
        }
    }
    
    /**
     * Update ringkasan total tagihan dan keterangan status
     */
    private void updateSummary(List<Appointment> unpaidAppointments) {
        if (unpaidAppointments == null || unpaidAppointments.isEmpty()) {
            lblTotalTagihan.setText("Rp 0");
            lblKeterangan.setText("✓ Tidak ada pembayaran yang tertunda. Semua lunas!");
            lblKeterangan.setTextFill(javafx.scene.paint.Color.web("#10B981")); // Green
        } else {
            // Hitung total
            Double totalBiaya = unpaidAppointments.stream()
                .mapToDouble(a -> a.getBiaya() != null ? a.getBiaya() : 0)
                .sum();
            
            lblTotalTagihan.setText(formatCurrency(totalBiaya));
            lblKeterangan.setText("Anda memiliki " + unpaidAppointments.size() + " pembayaran yang tertunda");
            lblKeterangan.setTextFill(javafx.scene.paint.Color.web("#DC2626")); // Red
        }
    }
    
    /**
     * Event handler ketika user klik tombol "Bayar"
     * 
     * Alur:
     * 1. Simulasikan proses pembayaran (QRIS, Transfer, dll)
     * 2. Update status di database menjadi 'PAID'
     * 3. Refresh TableView
     * 4. Tampilkan confirmation alert
     * 
     * @param appointment Appointment yang akan dibayar
     */
    private void handlePaymentButtonClick(Appointment appointment) {
        try {
            // Validasi
            if (appointment == null || appointment.getId() == null) {
                showAlert(Alert.AlertType.ERROR, "Error", "Data pembayaran tidak valid");
                return;
            }
            
            System.out.println("\n=== PROSES PEMBAYARAN ===");
            System.out.println("ID Appointment: " + appointment.getId());
            System.out.println("Dokter: " + appointment.getNamaDokter());
            System.out.println("Biaya: " + formatCurrency(appointment.getBiaya()));
            System.out.println("========================\n");
            
            // Tampilkan dialog konfirmasi
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Konfirmasi Pembayaran");
            confirmAlert.setHeaderText("Konfirmasi Pembayaran");
            confirmAlert.setContentText(
                "Dokter: " + appointment.getNamaDokter() + "\n" +
                "Biaya: " + formatCurrency(appointment.getBiaya()) + "\n\n" +
                "Lanjutkan pembayaran?"
            );
            
            if (confirmAlert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                // Update status di database menjadi PAID
                appointment.setPaymentStatus(PaymentStatus.PAID);
                appointmentRepository.save(appointment);
                
                System.out.println("✓ Pembayaran berhasil diproses untuk appointment ID: " + appointment.getId());
                
                // Tampilkan success alert
                showAlert(Alert.AlertType.INFORMATION, "Pembayaran Berhasil", 
                    "Terima kasih! Pembayaran Anda sudah diterima.\n" +
                    "Biaya: " + formatCurrency(appointment.getBiaya())
                );
                
                // Refresh data
                loadUnpaidAppointments();
            }
            
        } catch (Exception e) {
            System.err.println("✗ Error saat proses payment: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", 
                "Terjadi kesalahan saat memproses pembayaran: " + e.getMessage());
        }
    }
    
    /**
     * Helper method untuk format currency ke format Rupiah
     */
    private String formatCurrency(Double amount) {
        if (amount == null) return "Rp 0";
        return String.format("Rp %,.0f", amount);
    }
    
    /**
     * Helper method untuk menampilkan Alert dialog
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
