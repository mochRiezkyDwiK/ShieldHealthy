package com.healthy.healthy.controller;

import com.healthy.healthy.model.Appointment;
import com.healthy.healthy.model.PaymentStatus;
import com.healthy.healthy.model.User;
import com.healthy.healthy.model.UserSession;
import com.healthy.healthy.repository.AppointmentRepository;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * ✅ PaymentController - Constructor Injection (recommended by SonarQube)
 * Menampilkan tagihan yang belum dibayar dan detail pembayaran pasien
 */
@Component
public class PaymentController {
    
    // ============= Repository (Constructor Injection) =============
    private final AppointmentRepository appointmentRepository;
    
    @FXML private TableView<Appointment> tablePayment;
    @FXML private TableColumn<Appointment, String> colTanggal;
    @FXML private TableColumn<Appointment, String> colDokter;
    @FXML private TableColumn<Appointment, String> colBiaya;
    @FXML private TableColumn<Appointment, String> colStatus;
    @FXML private TableColumn<Appointment, Void> colAksi;
    
    @FXML private Label lblTotalTagihan;
    @FXML private Label lblKeterangan;
    
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");
    
    // ============= Constructor Injection =============
    public PaymentController(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }
    
    @FXML
    public void initialize() {
        // Platform.runLater memastikan komponen UI sudah di-inject oleh FXMLLoader
        Platform.runLater(() -> {
            System.out.println("✓ PaymentController initialized and UI is ready");
            
            try {
                if (tablePayment != null && lblTotalTagihan != null && lblKeterangan != null) {
                    setupTableColumns();
                    loadUnpaidAppointments();
                } else {
                    System.err.println("⚠ Some FXML components are NULL. Check fx:id in FXML!");
                    if (lblKeterangan != null) {
                        lblKeterangan.setText("⚠ Error: UI components tidak lengkap");
                    }
                }
            } catch (Exception e) {
                System.err.println("✗ Error saat initialize PaymentController: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
    
    private void setupTableColumns() {
        colTanggal.setCellValueFactory(cellData -> {
            var date = cellData.getValue().getTanggalJanji();
            return new SimpleStringProperty(date != null ? date.format(DATE_FORMAT) : "-");
        });
        
        colDokter.setCellValueFactory(new PropertyValueFactory<>("namaDokter"));
        
        colBiaya.setCellValueFactory(cellData -> {
            Double biaya = cellData.getValue().getBiaya();
            return new SimpleStringProperty(formatCurrency(biaya));
        });
        
        colStatus.setCellValueFactory(cellData -> {
            PaymentStatus status = cellData.getValue().getPaymentStatus();
            return new SimpleStringProperty(status != null ? status.name() : "UNPAID");
        });
        
        setupActionColumn();
    }
    
    private void setupActionColumn() {
        colAksi.setCellFactory(param -> new TableCell<>() {
            private final Button btnBayar = new Button("Bayar");
            
            {
                // Styling Button agar sesuai tema Shield Health
                btnBayar.setStyle("-fx-background-color: #10B981; -fx-text-fill: white; -fx-cursor: hand; -fx-font-weight: bold;");
                btnBayar.setMaxWidth(Double.MAX_VALUE);
                
                btnBayar.setOnAction(event -> {
                    Appointment appointment = getTableView().getItems().get(getIndex());
                    handlePaymentButtonClick(appointment);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(btnBayar);
                }
            }
        });
    }
    
    private void loadUnpaidAppointments() {
        User currentUser = UserSession.getUser();
        if (currentUser == null) {
            lblKeterangan.setText("⚠ Sesi berakhir. Silakan login kembali.");
            return;
        }
        
        try {
            // ✅ Memanggil method convenience dari AppointmentRepository
            // Method ini mengabstraksi @Query yang mencari appointment dengan paymentStatus = UNPAID
            List<Appointment> unpaidAppointments = appointmentRepository.findUnpaidAppointmentsByPasien(currentUser);
            
            tablePayment.getItems().clear();
            if (unpaidAppointments != null) {
                tablePayment.getItems().addAll(unpaidAppointments);
            }
            
            updateSummary(unpaidAppointments);
            
        } catch (Exception e) {
            System.err.println("✗ Gagal memuat data pembayaran: " + e.getMessage());
            lblKeterangan.setText("⚠ Gagal memuat data pembayaran.");
        }
    }
    
    private void updateSummary(List<Appointment> unpaidAppointments) {
        if (unpaidAppointments == null || unpaidAppointments.isEmpty()) {
            lblTotalTagihan.setText("Rp 0");
            lblKeterangan.setText("✓ Semua pembayaran lunas!");
            lblKeterangan.setStyle("-fx-text-fill: #10B981;");
        } else {
            double totalBiaya = unpaidAppointments.stream()
                .mapToDouble(a -> a.getBiaya() != null ? a.getBiaya() : 0.0)
                .sum();
            
            lblTotalTagihan.setText(formatCurrency(totalBiaya));
            lblKeterangan.setText("Ada " + unpaidAppointments.size() + " pembayaran tertunda.");
            lblKeterangan.setStyle("-fx-text-fill: #DC2626;");
        }
    }
    
    private void handlePaymentButtonClick(Appointment appointment) {
        if (appointment == null) return;

        // Dialog Konfirmasi sebelum membayar
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Konfirmasi Pembayaran");
        confirmAlert.setHeaderText("Bayar Tagihan Pasien");
        confirmAlert.setContentText("Anda akan membayar tagihan sebesar " + formatCurrency(appointment.getBiaya()) + " untuk Dokter " + appointment.getNamaDokter() + ".\nLanjutkan?");

        if (confirmAlert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                appointment.setPaymentStatus(PaymentStatus.PAID);
                appointmentRepository.save(appointment);
                
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Pembayaran Berhasil! Status telah diperbarui.");
                loadUnpaidAppointments(); // Refresh tabel
                
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Gagal memproses pembayaran: " + e.getMessage());
            }
        }
    }
    
    private String formatCurrency(Double amount) {
        if (amount == null) return "Rp 0";
        return String.format("Rp %,.0f", amount).replace(",", ".");
    }
    
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}