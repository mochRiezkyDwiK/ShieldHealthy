package com.healthy.healthy.controller;

import com.healthy.healthy.HealthyApplication;
import com.healthy.healthy.model.Appointment;
import com.healthy.healthy.model.AppointmentStatus;
import com.healthy.healthy.repository.AppointmentRepository;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class BookingManagementController {

    private static final Logger logger = LoggerFactory.getLogger(BookingManagementController.class);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String QUEUE_PREFIX = "A-";

    private final AppointmentRepository appointmentRepository;

    @FXML private Label lblBookingToday, lblPendingApproval, lblFinishedMonth;
    @FXML private DatePicker dpFromDate, dpToDate;
    @FXML private ComboBox<AppointmentStatus> cbStatus;

    @FXML private TableView<Appointment> tblBooking;
    @FXML private TableColumn<Appointment, Long> colId;
    @FXML private TableColumn<Appointment, String> colPasien, colDokter;
    @FXML private TableColumn<Appointment, LocalDateTime> colTanggal;
    @FXML private TableColumn<Appointment, Integer> colAntrian;
    @FXML private TableColumn<Appointment, AppointmentStatus> colStatus;
    @FXML private TableColumn<Appointment, Void> colAksi;

    private ObservableList<Appointment> bookingList = FXCollections.observableArrayList();
    private List<Appointment> allBookings;

    public BookingManagementController(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    @FXML
    public void initialize() {
        Platform.runLater(() -> {
            try {
                if (tblBooking == null) {
                    logger.error("❌ FATAL ERROR: tblBooking is NULL. Check fx:id in FXML!");
                    return;
                }
                
                setupTableColumns();
                setupStatusComboBox();
                loadBookingData();
                logger.info("✅ Booking Management Initialized Successfully");
            } catch (Exception e) {
                logger.error("❌ Init Error: {}", e.getMessage());
            }
        });
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        
        colPasien.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getPasien() != null ? 
            cellData.getValue().getPasien().getFullName() : "Unknown"));

        colDokter.setCellValueFactory(new PropertyValueFactory<>("namaDokter"));
        
        // FIX: Tanggal Column
        colTanggal.setCellValueFactory(new PropertyValueFactory<>("tanggalJanji"));
        colTanggal.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.format(DATE_TIME_FORMATTER));
            }
        });

        // FIX: Antrean Column
        colAntrian.setCellValueFactory(new PropertyValueFactory<>("nomorAntrean"));
        colAntrian.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item == 0) setText("-");
                else setText(String.format("%s%03d", QUEUE_PREFIX, item));
            }
        });

        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        setupActionButtons();
        tblBooking.setItems(bookingList);
    }

    private void setupActionButtons() {
        colAksi.setCellFactory(param -> new TableCell<>() {
            private final Button btnApprove = new Button("✅ ACC");
            private final Button btnReject = new Button("❌");
            private final HBox hbox = new HBox(5, btnApprove, btnReject);

            {
                btnApprove.setStyle("-fx-background-color: #10B981; -fx-text-fill: white; -fx-cursor: hand; -fx-font-weight: bold;");
                btnReject.setStyle("-fx-background-color: #EF4444; -fx-text-fill: white; -fx-cursor: hand;");
                hbox.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    Appointment apt = getTableView().getItems().get(getIndex());
                    btnApprove.setOnAction(e -> handleApproveBooking(apt));
                    btnReject.setOnAction(e -> handleRejectBooking(apt));
                    setGraphic(apt.getStatus() == AppointmentStatus.PENDING ? hbox : null);
                }
            }
        });
    }

    private void setupStatusComboBox() {
        if (cbStatus != null) {
            cbStatus.setItems(FXCollections.observableArrayList(AppointmentStatus.values()));
        }
    }

    public void loadBookingData() {
        try {
            allBookings = appointmentRepository.findAll();
            applyFilters();
            loadStatistics();
        } catch (Exception e) {
            logger.error("❌ Load Data Error: {}", e.getMessage());
        }
    }

    private void loadStatistics() {
        long today = allBookings.stream().filter(a -> a.getTanggalJanji().toLocalDate().equals(LocalDate.now())).count();
        long pending = allBookings.stream().filter(a -> a.getStatus() == AppointmentStatus.PENDING).count();
        
        if (lblBookingToday != null) lblBookingToday.setText(String.valueOf(today));
        if (lblPendingApproval != null) lblPendingApproval.setText(String.valueOf(pending));
    }

    @Transactional
    private void handleApproveBooking(Appointment apt) {
        try {
            if (apt == null) {
                logger.error("❌ Appointment is NULL");
                return;
            }
            
            // Show confirmation dialog
            if (!showConfirmDialog("Konfirmasi Persetujuan", 
                String.format("Setujui booking untuk pasien %s pada %s?",
                    apt.getPasien() != null ? apt.getPasien().getFullName() : "Unknown",
                    apt.getTanggalJanji().format(DATE_TIME_FORMATTER)))) {
                return;
            }
            
            logger.info("✅ Approving booking ID: {}", apt.getId());
            
            // Update status
            apt.setStatus(AppointmentStatus.CONFIRMED);
            
            // Generate queue number: count CONFIRMED appointments on the same date + 1
            long countConfirmedToday = allBookings.stream()
                    .filter(a -> a.getTanggalJanji().toLocalDate()
                            .equals(apt.getTanggalJanji().toLocalDate()) 
                            && a.getStatus() == AppointmentStatus.CONFIRMED
                            && a.getId() != apt.getId())  // Exclude current appointment
                    .count();
            
            int queueNumber = (int) (countConfirmedToday + 1);
            apt.setNomorAntrean(queueNumber);
            
            logger.info("📝 Generated queue number: {}{}", QUEUE_PREFIX, String.format("%03d", queueNumber));
            
            // Save to database
            Appointment saved = appointmentRepository.save(apt);
            logger.info("💾 Appointment saved with ID: {}", saved.getId());
            
            // Show success message
            showSuccessAlert("Persetujuan Berhasil", 
                String.format("✅ Booking Disetujui!\n\n" +
                    "Pasien: %s\n" +
                    "Dokter: %s\n" +
                    "No. Antrian: %s%03d\n" +
                    "Waktu: %s",
                    apt.getPasien() != null ? apt.getPasien().getFullName() : "Unknown",
                    apt.getNamaDokter(),
                    QUEUE_PREFIX,
                    queueNumber,
                    apt.getTanggalJanji().format(DATE_TIME_FORMATTER)
                ));
            
            // Refresh table
            loadBookingData();
            
        } catch (Exception e) {
            logger.error("❌ Error approving booking: {}", e.getMessage());
            e.printStackTrace();
            showErrorAlert("Error", "Gagal menyetujui booking:\n" + e.getMessage());
        }
    }

    @Transactional
    private void handleRejectBooking(Appointment apt) {
        try {
            if (apt == null) {
                logger.error("❌ Appointment is NULL");
                return;
            }
            
            // Show confirmation dialog
            if (!showConfirmDialog("Konfirmasi Penolakan", 
                String.format("Tolak booking untuk pasien %s?",
                    apt.getPasien() != null ? apt.getPasien().getFullName() : "Unknown"))) {
                return;
            }
            
            logger.info("❌ Rejecting booking ID: {}", apt.getId());
            
            apt.setStatus(AppointmentStatus.CANCELLED);
            appointmentRepository.save(apt);
            
            logger.info("✅ Booking rejected");
            
            showSuccessAlert("Penolakan Berhasil", "✅ Booking ditolak dan status diubah menjadi CANCELLED");
            
            loadBookingData();
            
        } catch (Exception e) {
            logger.error("❌ Error rejecting booking: {}", e.getMessage());
            showErrorAlert("Error", "Gagal menolak booking:\n" + e.getMessage());
        }
    }

    @FXML
    public void handleFilterBooking() {
        applyFilters();
    }

    private void applyFilters() {
        List<Appointment> filtered = allBookings.stream().filter(apt -> {
            if (cbStatus.getValue() != null && apt.getStatus() != cbStatus.getValue()) return false;
            if (dpFromDate.getValue() != null && apt.getTanggalJanji().toLocalDate().isBefore(dpFromDate.getValue())) return false;
            return true;
        }).collect(Collectors.toList());
        bookingList.setAll(filtered);
    }

    @FXML
    public void handleRefreshBooking() {
        loadBookingData();
    }

    @FXML
    public void handleResetFilter() {
        dpFromDate.setValue(null);
        dpToDate.setValue(null);
        cbStatus.setValue(null);
        loadBookingData();
    }

    @FXML
    public void handleCreateBooking() {
        try {
            logger.info("📋 Opening booking creation dialog...");
            
            // Load booking form FXML
            FXMLLoader loader = new FXMLLoader(
                new ClassPathResource("fxml/user_booking_form.fxml").getURL());
            loader.setControllerFactory(HealthyApplication.getContext()::getBean);
            
            Parent root = loader.load();
            
            // Create new window
            Stage dialogStage = new Stage();
            dialogStage.setTitle("📅 Buat Booking Baru");
            dialogStage.setScene(new Scene(root, 600, 700));
            dialogStage.setResizable(false);
            
            // Show and wait
            dialogStage.showAndWait();
            
            // Refresh data after dialog closes
            loadBookingData();
            logger.info("✅ Booking dialog closed, refreshing data");
            
        } catch (Exception e) {
            logger.error("❌ Error opening booking dialog: {}", e.getMessage());
            e.printStackTrace();
            showErrorAlert("Dialog Error", "Gagal membuka form booking:\n" + e.getMessage());
        }
    }

    @FXML
    public void handleLogout() {
        try {
            Stage stage = (Stage) Stage.getWindows().filtered(Window::isShowing).get(0);
            FXMLLoader loader = new FXMLLoader(new ClassPathResource("fxml/login.fxml").getURL());
            loader.setControllerFactory(HealthyApplication.getContext()::getBean);
            stage.setScene(new Scene(loader.load(), 1400, 800));
        } catch (Exception e) {
            logger.error("❌ Logout Error: {}", e.getMessage());
        }
    }

    // ==================== HELPER METHODS ====================

    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccessAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private boolean showConfirmDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait()
            .filter(bt -> bt == ButtonType.OK)
            .isPresent();
    }
}