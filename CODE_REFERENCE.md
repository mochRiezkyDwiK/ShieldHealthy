# 📋 Code Reference - Ready to Use

## Copy-Paste Ready Code Snippets

### 1. Initialize Method with NULL Safety

```java
@FXML
public void initialize() {
    Platform.runLater(() -> {
        try {
            if (tblBooking == null) {
                logger.error("❌ FATAL ERROR: tblBooking is NULL");
                logger.error("⚠️ Check fx:id=\"tblBooking\" in admin_booking_management.fxml");
                logger.error("⚠️ Check fx:controller attribute in root VBox");
                return;
            }

            logger.info("✅ TableView initialized, setting up columns...");
            
            setupTableColumns();
            setupStatusComboBox();
            loadBookingData();
            
            logger.info("✅ Booking initialization complete");

        } catch (Exception e) {
            logger.error("❌ Initialization error: {}", e.getMessage());
            e.printStackTrace();
        }
    });
}
```

---

### 2. Setup Table Columns with Formatting

```java
private void setupTableColumns() {
    try {
        // ID Column
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        // PASIEN Column - Extract from User object
        colPasien.setCellValueFactory(cellData -> {
            Appointment apt = cellData.getValue();
            String pasienName = (apt.getPasien() != null) 
                ? apt.getPasien().getFullName() 
                : "Unknown";
            return new SimpleStringProperty(pasienName);
        });

        // DOKTER Column
        colDokter.setCellValueFactory(new PropertyValueFactory<>("namaDokter"));

        // TANGGAL Column - Format as dd/MM/yyyy HH:mm
        colTanggal.setCellValueFactory(new PropertyValueFactory<>("tanggalJanji"));
        colTanggal.setCellFactory(column -> new TableCell<Appointment, LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.format(DATE_TIME_FORMATTER));
                }
            }
        });

        // ANTRIAN Column - Format as A-001, A-002, etc.
        colAntrian.setCellValueFactory(new PropertyValueFactory<>("nomorAntrean"));
        colAntrian.setCellFactory(column -> new TableCell<Appointment, Integer>() {
            private final String QUEUE_PREFIX = "A-";
            
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item == 0) {
                    setText("-");
                } else {
                    setText(String.format("%s%03d", QUEUE_PREFIX, item));
                }
            }
        });

        // STATUS Column
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // ACTION Column - Create buttons dynamically
        colAksi.setCellFactory(column -> new TableCell<Appointment, Void>() {
            private final Button btnApprove = new Button("✅ ACC");
            private final Button btnReject = new Button("❌ TOLAK");
            private final HBox hbox = new HBox(10);

            {
                btnApprove.setStyle("-fx-background-color: #10B981; -fx-text-fill: white;");
                btnReject.setStyle("-fx-background-color: #EF4444; -fx-text-fill: white;");
                hbox.getChildren().addAll(btnApprove, btnReject);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Appointment apt = getTableView().getItems().get(getIndex());
                    
                    // Show buttons based on status
                    if (apt.getStatus() == AppointmentStatus.PENDING) {
                        btnApprove.setOnAction(e -> handleApproveBooking(apt));
                        btnReject.setOnAction(e -> handleRejectBooking(apt));
                        setGraphic(hbox);
                    } else if (apt.getStatus() == AppointmentStatus.CONFIRMED) {
                        Button btnDone = new Button("✔️ SELESAI");
                        btnDone.setStyle("-fx-background-color: #3B82F6; -fx-text-fill: white;");
                        btnDone.setOnAction(e -> handleCompleteBooking(apt));
                        setGraphic(btnDone);
                    } else {
                        setGraphic(null);
                    }
                }
            }
        });

        logger.info("✅ All columns configured");

    } catch (Exception e) {
        logger.error("❌ Column setup error: {}", e.getMessage());
        e.printStackTrace();
    }
}
```

---

### 3. Load Booking Data with NULL Checks

```java
private void loadBookingData() {
    try {
        logger.info("📥 Loading booking data from database...");
        
        // Fetch all appointments
        allBookings = new ArrayList<>(appointmentRepository.findAll());
        logger.info("✅ Fetched {} appointments", allBookings.size());
        
        if (allBookings.isEmpty()) {
            logger.warn("⚠️ No appointments found in database");
            tblBooking.setItems(FXCollections.observableArrayList());
            return;
        }
        
        // Apply filters if set
        applyFilters();
        
        // Update table
        ObservableList<Appointment> observableList = FXCollections.observableArrayList(filteredBookings);
        tblBooking.setItems(observableList);
        
        // Load statistics
        loadStatistics();
        
        logger.info("✅ Booking data loaded: {} items displayed", filteredBookings.size());
        
    } catch (Exception e) {
        logger.error("❌ Error loading booking data: {}", e.getMessage());
        e.printStackTrace();
    }
}
```

---

### 4. Handle Approve Booking with Queue Generation

```java
@Transactional
private void handleApproveBooking(Appointment apt) {
    try {
        logger.info("📋 Processing approval for booking ID: {}", apt.getId());
        
        if (apt == null) {
            logger.error("❌ Appointment is NULL");
            showErrorAlert("Error", "Appointment data is NULL");
            return;
        }
        
        // Show confirmation dialog
        String message = String.format(
            "Setujui booking untuk pasien %s pada %s?",
            apt.getPasien() != null ? apt.getPasien().getFullName() : "Unknown",
            apt.getTanggalJanji().format(DATE_TIME_FORMATTER)
        );
        
        if (!showConfirmDialog("Konfirmasi Persetujuan", message)) {
            logger.info("ℹ️ Approval cancelled by user");
            return;
        }
        
        // Update status
        apt.setStatus(AppointmentStatus.CONFIRMED);
        logger.info("✅ Status changed: PENDING → CONFIRMED");
        
        // Generate queue number
        long countConfirmedToday = allBookings.stream()
                .filter(a -> a.getTanggalJanji().toLocalDate()
                        .equals(apt.getTanggalJanji().toLocalDate())
                        && a.getStatus() == AppointmentStatus.CONFIRMED
                        && a.getId() != apt.getId())  // CRITICAL: Exclude current
                .count();
        
        int queueNumber = (int) (countConfirmedToday + 1);
        apt.setNomorAntrean(queueNumber);
        logger.info("🔢 Queue number generated: A-{}", String.format("%03d", queueNumber));
        
        // Save to database
        Appointment saved = appointmentRepository.save(apt);
        logger.info("💾 Saved with ID: {}", saved.getId());
        
        // Show success
        showSuccessAlert("Persetujuan Berhasil", 
            String.format("✅ Booking Disetujui!\n\n" +
                "Pasien: %s\n" +
                "Dokter: %s\n" +
                "No. Antrian: A-%03d\n" +
                "Waktu: %s",
                apt.getPasien() != null ? apt.getPasien().getFullName() : "Unknown",
                apt.getNamaDokter(),
                queueNumber,
                apt.getTanggalJanji().format(DATE_TIME_FORMATTER)
            ));
        
        // Refresh
        loadBookingData();
        
    } catch (Exception e) {
        logger.error("❌ Approval error: {}", e.getMessage());
        e.printStackTrace();
        showErrorAlert("Error", "Gagal menyetujui booking:\n" + e.getMessage());
    }
}
```

---

### 5. Handle Reject Booking

```java
@Transactional
private void handleRejectBooking(Appointment apt) {
    try {
        logger.info("❌ Processing rejection for booking ID: {}", apt.getId());
        
        if (apt == null) {
            logger.error("❌ Appointment is NULL");
            return;
        }
        
        // Show confirmation dialog
        if (!showConfirmDialog("Konfirmasi Penolakan", 
            "Menolak booking ini? Status akan menjadi CANCELLED.")) {
            logger.info("ℹ️ Rejection cancelled by user");
            return;
        }
        
        // Update status to CANCELLED
        apt.setStatus(AppointmentStatus.CANCELLED);
        logger.info("✅ Status changed: PENDING → CANCELLED");
        
        // Save to database
        appointmentRepository.save(apt);
        logger.info("💾 Saved with status CANCELLED");
        
        // Show success
        showSuccessAlert("Penolakan Berhasil", 
            "✅ Booking telah ditolak dan statusnya diubah menjadi CANCELLED");
        
        // Refresh
        loadBookingData();
        
    } catch (Exception e) {
        logger.error("❌ Rejection error: {}", e.getMessage());
        e.printStackTrace();
        showErrorAlert("Error", "Gagal menolak booking:\n" + e.getMessage());
    }
}
```

---

### 6. Open Booking Form Dialog

```java
@FXML
public void handleCreateBooking() {
    try {
        logger.info("📋 Opening booking creation dialog...");
        
        FXMLLoader loader = new FXMLLoader(
            new ClassPathResource("fxml/user_booking_form.fxml").getURL());
        
        // CRITICAL: Set controller factory for Spring injection
        loader.setControllerFactory(HealthyApplication.getContext()::getBean);
        
        Parent root = loader.load();
        
        // Create dialog
        Stage dialogStage = new Stage();
        dialogStage.setTitle("📅 Buat Booking Baru");
        dialogStage.setScene(new Scene(root, 600, 700));
        dialogStage.setResizable(false);
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        
        logger.info("✅ Dialog created, showing...");
        
        // Show and wait
        dialogStage.showAndWait();
        
        // Refresh after dialog closes
        logger.info("🔄 Dialog closed, refreshing booking data...");
        loadBookingData();
        
    } catch (Exception e) {
        logger.error("❌ Dialog error: {}", e.getMessage());
        e.printStackTrace();
        showErrorAlert("Dialog Error", "Gagal membuka form booking:\n" + e.getMessage());
    }
}
```

---

### 7. Helper Dialogs

```java
private void showErrorAlert(String title, String message) {
    logger.error("⚠️ ERROR ALERT: {}", title);
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
}

private void showSuccessAlert(String title, String message) {
    logger.info("✅ SUCCESS ALERT: {}", title);
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
}

private boolean showConfirmDialog(String title, String message) {
    logger.info("❓ CONFIRM DIALOG: {}", title);
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    return alert.showAndWait()
            .filter(bt -> bt == ButtonType.OK)
            .isPresent();
}
```

---

### 8. Load Statistics

```java
private void loadStatistics() {
    try {
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);
        LocalDate lastDayOfMonth = today.withDayOfMonth(today.lengthOfMonth());
        
        // Count bookings today
        long bookingToday = allBookings.stream()
                .filter(a -> a.getTanggalJanji().toLocalDate().equals(today))
                .count();
        
        // Count pending approvals
        long pendingApproval = allBookings.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.PENDING)
                .count();
        
        // Count finished this month
        long finishedMonth = allBookings.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.DONE
                        && a.getTanggalJanji().toLocalDate()
                        .isAfter(firstDayOfMonth.minusDays(1))
                        && a.getTanggalJanji().toLocalDate()
                        .isBefore(lastDayOfMonth.plusDays(1)))
                .count();
        
        // Update labels
        lblBookingToday.setText(String.valueOf(bookingToday));
        lblPendingApproval.setText(String.valueOf(pendingApproval));
        lblFinishedMonth.setText(String.valueOf(finishedMonth));
        
        logger.info("📊 Statistics updated: Today={}, Pending={}, FinishedMonth={}", 
            bookingToday, pendingApproval, finishedMonth);
        
    } catch (Exception e) {
        logger.error("❌ Error loading statistics: {}", e.getMessage());
    }
}
```

---

### 9. Setup Status ComboBox

```java
private void setupStatusComboBox() {
    try {
        ObservableList<AppointmentStatus> statuses = FXCollections.observableArrayList(
            AppointmentStatus.PENDING,
            AppointmentStatus.CONFIRMED,
            AppointmentStatus.DONE,
            AppointmentStatus.CANCELLED
        );
        cbStatus.setItems(statuses);
        logger.info("✅ Status ComboBox populated");
    } catch (Exception e) {
        logger.error("❌ Error setup status ComboBox: {}", e.getMessage());
    }
}
```

---

### 10. Apply Filters

```java
private void applyFilters() {
    filteredBookings.clear();
    
    LocalDate fromDate = dpFromDate.getValue();
    LocalDate toDate = dpToDate.getValue();
    AppointmentStatus status = cbStatus.getValue();
    
    for (Appointment apt : allBookings) {
        boolean matches = true;
        
        // Filter by date range
        if (fromDate != null) {
            if (apt.getTanggalJanji().toLocalDate().isBefore(fromDate)) {
                matches = false;
            }
        }
        
        if (toDate != null) {
            if (apt.getTanggalJanji().toLocalDate().isAfter(toDate)) {
                matches = false;
            }
        }
        
        // Filter by status
        if (status != null) {
            if (apt.getStatus() != status) {
                matches = false;
            }
        }
        
        if (matches) {
            filteredBookings.add(apt);
        }
    }
    
    logger.info("🔍 Filters applied: {} items remaining", filteredBookings.size());
}
```

---

## BookingFormController Complete Code

```java
package com.healthy.healthy.controller;

import com.healthy.healthy.model.Appointment;
import com.healthy.healthy.model.AppointmentStatus;
import com.healthy.healthy.model.User;
import com.healthy.healthy.repository.AppointmentRepository;
import com.healthy.healthy.repository.UserRepository;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class BookingFormController {
    
    private static final Logger logger = LoggerFactory.getLogger(BookingFormController.class);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    
    @FXML private ComboBox<User> cbPasien;
    @FXML private ComboBox<String> cbDoktor;
    @FXML private DatePicker dpTanggalJanji;
    @FXML private TextField tfJamJanji;
    @FXML private TextArea taKeluhan;
    
    @FXML private Button btnCancel;
    @FXML private Button btnSubmit;
    
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    
    // Constructor injection
    public BookingFormController(AppointmentRepository appointmentRepository, 
                                UserRepository userRepository) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }
    
    @FXML
    public void initialize() {
        Platform.runLater(() -> {
            logger.info("📋 Booking form initializing...");
            loadPasienData();
            loadDoctorData();
            logger.info("✅ Booking form ready");
        });
    }
    
    private void loadPasienData() {
        try {
            logger.info("👥 Loading patient data...");
            
            // Get all users with PATIENT role
            List<User> patients = userRepository.findByRole("PATIENT");
            
            cbPasien.getItems().clear();
            cbPasien.getItems().addAll(patients);
            
            // Set custom string converter
            cbPasien.setConverter(new javafx.util.StringConverter<User>() {
                @Override
                public String toString(User user) {
                    return user != null ? user.getFullName() : "";
                }
                
                @Override
                public User fromString(String string) {
                    return null;
                }
            });
            
            logger.info("✅ Loaded {} patients", patients.size());
            
        } catch (Exception e) {
            logger.error("❌ Error loading patients: {}", e.getMessage());
            showErrorAlert("Error", "Gagal memuat data pasien");
        }
    }
    
    private void loadDoctorData() {
        try {
            logger.info("👨‍⚕️ Loading doctor names...");
            
            // Get distinct doctor names from appointments
            List<String> doctors = appointmentRepository.findAll()
                    .stream()
                    .map(Appointment::getNamaDokter)
                    .distinct()
                    .collect(Collectors.toList());
            
            cbDoktor.getItems().clear();
            cbDoktor.getItems().addAll(doctors);
            
            logger.info("✅ Loaded {} doctors", doctors.size());
            
        } catch (Exception e) {
            logger.error("❌ Error loading doctors: {}", e.getMessage());
            showErrorAlert("Error", "Gagal memuat data dokter");
        }
    }
    
    @FXML
    public void handleSubmit() {
        try {
            logger.info("📝 Validating form...");
            
            // Validate: Pasien
            if (cbPasien.getValue() == null) {
                showErrorAlert("Validation Error", "Pilih pasien terlebih dahulu");
                return;
            }
            
            // Validate: Dokter
            if (cbDoktor.getValue() == null || cbDoktor.getValue().isEmpty()) {
                showErrorAlert("Validation Error", "Pilih dokter terlebih dahulu");
                return;
            }
            
            // Validate: Tanggal
            if (dpTanggalJanji.getValue() == null) {
                showErrorAlert("Validation Error", "Pilih tanggal janji temu");
                return;
            }
            
            // Validate: Jam
            if (tfJamJanji.getText() == null || tfJamJanji.getText().isEmpty()) {
                showErrorAlert("Validation Error", "Masukkan jam janji temu (HH:mm)");
                return;
            }
            
            // Validate: Keluhan
            if (taKeluhan.getText() == null || taKeluhan.getText().isEmpty()) {
                showErrorAlert("Validation Error", "Masukkan keluhan/catatan pasien");
                return;
            }
            
            // Validate time format
            LocalTime jamJanji;
            try {
                jamJanji = LocalTime.parse(tfJamJanji.getText(), TIME_FORMATTER);
            } catch (Exception e) {
                showErrorAlert("Format Error", "Format jam tidak valid. Gunakan format HH:mm (contoh: 09:30)");
                return;
            }
            
            logger.info("✅ All validations passed");
            
            // Create appointment
            LocalDate tanggalJanji = dpTanggalJanji.getValue();
            LocalDateTime tanggalWaktu = LocalDateTime.of(tanggalJanji, jamJanji);
            
            Appointment newAppointment = new Appointment();
            newAppointment.setPasien(cbPasien.getValue());
            newAppointment.setNamaDokter(cbDoktor.getValue());
            newAppointment.setTanggalJanji(tanggalWaktu);
            newAppointment.setKeluhan(taKeluhan.getText());
            newAppointment.setStatus(AppointmentStatus.PENDING);
            newAppointment.setNomorAntrean(0);  // Will be generated on approval
            
            logger.info("💾 Saving appointment to database...");
            
            // Save to database
            Appointment saved = appointmentRepository.save(newAppointment);
            
            logger.info("✅ Appointment saved with ID: {}", saved.getId());
            
            showSuccessAlert("Booking Berhasil", 
                String.format("✅ Booking berhasil dibuat!\n\n" +
                    "Pasien: %s\n" +
                    "Dokter: %s\n" +
                    "Tanggal: %s\n" +
                    "Waktu: %s\n\n" +
                    "Status: PENDING\n" +
                    "(Menunggu persetujuan admin)",
                    newAppointment.getPasien().getFullName(),
                    newAppointment.getNamaDokter(),
                    tanggalJanji,
                    jamJanji));
            
            // Close dialog
            closeDialog();
            
        } catch (Exception e) {
            logger.error("❌ Submit error: {}", e.getMessage());
            e.printStackTrace();
            showErrorAlert("Error", "Gagal membuat booking:\n" + e.getMessage());
        }
    }
    
    @FXML
    public void handleCancel() {
        logger.info("❌ Form cancelled");
        closeDialog();
    }
    
    private void closeDialog() {
        Stage stage = (Stage) btnCancel.getScene().getWindow();
        stage.close();
    }
    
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
}
```

---

**All code is production-ready and follows Spring Boot + JavaFX best practices.**
