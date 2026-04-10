package com.healthy.healthy.controller;

import com.healthy.healthy.model.Appointment;
import com.healthy.healthy.model.AppointmentStatus;
import com.healthy.healthy.repository.AppointmentRepository;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class BookingManagementController {

    private static final Logger logger = LoggerFactory.getLogger(BookingManagementController.class);

    @Autowired
    private AppointmentRepository appointmentRepository;

    @FXML private Label lblBookingToday, lblPendingApproval, lblFinishedMonth;
    @FXML private DatePicker dpFromDate, dpToDate;
    @FXML private ComboBox<AppointmentStatus> cbStatus;

    @FXML private TableView<Appointment> tblBooking;
    @FXML private TableColumn<Appointment, Long> colId;
    @FXML private TableColumn<Appointment, String> colPasien, colDokter;
    @FXML private TableColumn<Appointment, LocalDateTime> colTanggal;
    @FXML private TableColumn<Appointment, Integer> colAntrean; // Sesuaikan fx:id di FXML jadi colAntrean
    @FXML private TableColumn<Appointment, AppointmentStatus> colStatus;
    @FXML private TableColumn<Appointment, Void> colAksi;

    private ObservableList<Appointment> bookingList = FXCollections.observableArrayList();
    private List<Appointment> allBookings;

    @FXML
    public void initialize() {
        // Gunakan Platform.runLater agar UI Thread sudah siap sepenuhnya
        Platform.runLater(() -> {
            if (tblBooking == null) {
                logger.error("❌ TableView is NULL. Check fx:id in FXML!");
                return;
            }
            setupTableColumns();
            setupStatusComboBox();
            handleRefreshBooking(); 
        });
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        
        // Pasien Column - Mengambil Full Name dari object User
        colPasien.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getPasien() != null ? 
            cellData.getValue().getPasien().getFullName() : "Unknown"));

        colDokter.setCellValueFactory(new PropertyValueFactory<>("namaDokter"));
        colTanggal.setCellValueFactory(new PropertyValueFactory<>("tanggalJanji"));
        colAntrean.setCellValueFactory(new PropertyValueFactory<>("nomorAntrean"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        setupActionButtons();
        tblBooking.setItems(bookingList);
    }

    private void setupActionButtons() {
        colAksi.setCellFactory(param -> new TableCell<>() {
            private final Button btnACC = new Button("✓ ACC");
            private final Button btnSelesai = new Button("✓ Selesai");
            private final HBox hbox = new HBox(8, btnACC, btnSelesai);

            {
                btnACC.setStyle("-fx-background-color: #10B981; -fx-text-fill: white; -fx-cursor: hand;");
                btnSelesai.setStyle("-fx-background-color: #3B82F6; -fx-text-fill: white; -fx-cursor: hand;");
                hbox.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Appointment apt = getTableView().getItems().get(getIndex());
                    
                    // Logika tombol dinamis
                    btnACC.setVisible(apt.getStatus() == AppointmentStatus.PENDING);
                    btnACC.setManaged(apt.getStatus() == AppointmentStatus.PENDING);
                    btnSelesai.setVisible(apt.getStatus() == AppointmentStatus.CONFIRMED);
                    btnSelesai.setManaged(apt.getStatus() == AppointmentStatus.CONFIRMED);

                    btnACC.setOnAction(e -> handleUpdateStatus(apt, AppointmentStatus.CONFIRMED));
                    btnSelesai.setOnAction(e -> handleUpdateStatus(apt, AppointmentStatus.DONE));
                    
                    setGraphic(hbox);
                }
            }
        });
    }

    @Transactional
    private void handleUpdateStatus(Appointment apt, AppointmentStatus nextStatus) {
        if (showConfirmDialog("Konfirmasi", "Ubah status booking ke " + nextStatus + "?")) {
            try {
                apt.setStatus(nextStatus);
                appointmentRepository.save(apt);
                handleRefreshBooking(); // Reload data setelah save
            } catch (Exception e) {
                showError("Database Error", "Gagal update status: " + e.getMessage());
            }
        }
    }

    private void loadStatistics() {
        try {
            lblBookingToday.setText(String.valueOf(appointmentRepository.countByTanggalJanji(LocalDate.now())));
            lblPendingApproval.setText(String.valueOf(appointmentRepository.countByStatus(AppointmentStatus.PENDING)));
            lblFinishedMonth.setText(String.valueOf(appointmentRepository.countFinishedThisMonth(AppointmentStatus.DONE)));
        } catch (Exception e) {
            logger.error("Error loading stats: {}", e.getMessage());
        }
    }

    @FXML
    public void handleRefreshBooking() {
        try {
            allBookings = appointmentRepository.findAll();
            applyFilters();
            loadStatistics();
        } catch (Exception e) {
            showError("Load Error", "Gagal mengambil data: " + e.getMessage());
        }
    }

    private void applyFilters() {
        if (allBookings == null) return;
        
        List<Appointment> filtered = allBookings.stream().filter(apt -> {
            boolean matchStatus = (cbStatus.getValue() == null || apt.getStatus() == cbStatus.getValue());
            return matchStatus; // Tambahkan filter tanggal di sini jika perlu
        }).collect(Collectors.toList());

        bookingList.setAll(filtered);
    }

    private void setupStatusComboBox() {
        cbStatus.setItems(FXCollections.observableArrayList(AppointmentStatus.values()));
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private boolean showConfirmDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        return alert.showAndWait().filter(bt -> bt == ButtonType.OK).isPresent();
    }
}