package com.healthy.healthy.controller;

import com.healthy.healthy.model.Appointment;
import com.healthy.healthy.model.AppointmentStatus;
import com.healthy.healthy.model.User;
import com.healthy.healthy.repository.AppointmentRepository;
import com.healthy.healthy.repository.UserRepository;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ✅ BookingFormController - Dialog untuk membuat booking baru
 * 
 * Spesifikasi:
 * 1. FXML Injection: Semua @FXML fields sesuai dengan fx:id di user_booking_form.fxml
 * 2. Data Loading: Platform.runLater() dengan proper NULL checking
 * 3. Database Save: @Transactional dengan konversi LocalDateTime
 * 4. Post-Save: Alert sukses dan tutup window
 */
@Component
public class BookingFormController {

    private static final Logger logger = LoggerFactory.getLogger(BookingFormController.class);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    // ==================== DEPENDENCIES ====================
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    // ==================== FXML COMPONENTS (MUST MATCH fx:id in FXML) ====================
    @FXML private ComboBox<User> cbPasien;           // fx:id="cbPasien"
    @FXML private ComboBox<String> cbDoktor;         // fx:id="cbDoktor"
    @FXML private DatePicker dpTanggalJanji;         // fx:id="dpTanggalJanji"
    @FXML private TextField tfJamJanji;              // fx:id="tfJamJanji"
    @FXML private TextArea taKeluhan;                // fx:id="taKeluhan"
    @FXML private Button btnCancel;                  // fx:id="btnCancel"
    @FXML private Button btnSubmit;                  // fx:id="btnSubmit"

    // ==================== CONSTRUCTOR ====================
    public BookingFormController(AppointmentRepository appointmentRepository, 
                                 UserRepository userRepository) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }

    // ==================== INITIALIZATION ====================
    /**
     * Initialize dijalankan saat FXML di-load.
     * Menggunakan Platform.runLater() untuk ensure FX UI thread ready.
     */
    @FXML
    public void initialize() {
        logger.info("🚀 [BookingFormController] Initializing...");
        
        // ⭐ CRUCIAL: Use Platform.runLater() to avoid race condition
        Platform.runLater(() -> {
            try {
                // Verify all FXML components are injected
                if (cbPasien == null) {
                    logger.error("❌ cbPasien is NULL - Check fx:id='cbPasien' in FXML");
                    return;
                }
                if (dpTanggalJanji == null) {
                    logger.error("❌ dpTanggalJanji is NULL - Check fx:id='dpTanggalJanji' in FXML");
                    return;
                }
                
                logger.info("✅ All FXML components injected successfully");
                
                // Load data dari database
                setupPasienComboBox();
                setupDoctorComboBox();
                
                // Set default date to today
                if (dpTanggalJanji != null) {
                    dpTanggalJanji.setValue(LocalDate.now());
                    logger.info("✅ DatePicker default value set to today: {}", LocalDate.now());
                }
                
                logger.info("✅ Booking Form initialization COMPLETE");
                
            } catch (Exception e) {
                logger.error("❌ Initialization Error: {}", e.getMessage());
                e.printStackTrace();
            }
        });
    }

    // ==================== DATA LOADING ====================

    /**
     * Setup ComboBox Pasien - Load all PATIENT users from database
     * Display: FullName (ID: xxx)
     */
    private void setupPasienComboBox() {
        try {
            logger.info("📥 Loading PATIENT users from database...");
            
            if (cbPasien == null) {
                logger.error("❌ cbPasien is NULL, cannot setup");
                return;
            }
            
            // Load patients dengan role PATIENT
            List<User> patients = userRepository.findAll().stream()
                    .filter(u -> "PATIENT".equalsIgnoreCase(u.getRole()))
                    .collect(Collectors.toList());
            
            logger.info("✅ Found {} PATIENT users", patients.size());
            
            cbPasien.setItems(FXCollections.observableArrayList(patients));
            
            // Set custom StringConverter untuk display FullName, bukan object address
            cbPasien.setConverter(new StringConverter<User>() {
                @Override
                public String toString(User user) {
                    if (user == null) return "";
                    return user.getFullName() + " (ID: " + user.getId() + ")";
                }
                
                @Override
                public User fromString(String string) {
                    return null;
                }
            });
            
            logger.info("✅ Pasien ComboBox setup complete");
            
        } catch (Exception e) {
            logger.error("❌ Error loading patients: {}", e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Setup ComboBox Dokter - Load all DOCTOR users from database
     */
    private void setupDoctorComboBox() {
        try {
            logger.info("📥 Loading DOCTOR users from database...");
            
            if (cbDoktor == null) {
                logger.error("❌ cbDoktor is NULL, cannot setup");
                return;
            }
            
            // Load doctors dengan role DOCTOR
            List<String> doctors = userRepository.findAll().stream()
                    .filter(u -> "DOCTOR".equalsIgnoreCase(u.getRole()))
                    .map(User::getFullName)
                    .distinct()
                    .collect(Collectors.toList());
            
            logger.info("✅ Found {} DOCTOR users", doctors.size());
            
            cbDoktor.setItems(FXCollections.observableArrayList(doctors));
            
            logger.info("✅ Dokter ComboBox setup complete");
            
        } catch (Exception e) {
            logger.error("❌ Error loading doctors: {}", e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================== BUTTON ACTIONS ====================

    /**
     * handleSubmit() - Save new booking to database
     * 
     * Proses:
     * 1. Validasi semua field terisi
     * 2. Parse jam (HH:mm) menjadi LocalTime
     * 3. Kombinasikan DatePicker + LocalTime → LocalDateTime
     * 4. Create Appointment object
     * 5. Save ke database
     * 6. Show success alert
     * 7. Close dialog
     */
    @FXML
    @Transactional
    public void handleSubmit() {
        try {
            logger.info("📋 [handleSubmit] Processing form submission...");
            
            // ==================== STEP 1: VALIDASI INPUT ====================
            if (!isFormValid()) {
                logger.warn("⚠️ Form validation failed");
                showAlert(Alert.AlertType.WARNING, 
                    "Data Tidak Lengkap", 
                    "❌ Harap isi semua field yang bertanda *");
                return;
            }
            
            logger.info("✅ Form validation passed");
            
            // ==================== STEP 2: GET DATA FROM FORM ====================
            User pasien = cbPasien.getValue();
            String namaDokter = cbDoktor.getValue();
            LocalDate tanggal = dpTanggalJanji.getValue();
            String jamStr = tfJamJanji.getText().trim();
            String keluhan = taKeluhan.getText().trim();
            
            logger.info("📝 Form data extracted:");
            logger.info("   - Pasien: {}", pasien.getFullName());
            logger.info("   - Dokter: {}", namaDokter);
            logger.info("   - Tanggal: {}", tanggal);
            logger.info("   - Jam: {}", jamStr);
            
            // ==================== STEP 3: PARSE TIME ====================
            LocalTime jam;
            try {
                jam = LocalTime.parse(jamStr, TIME_FORMATTER);
                logger.info("✅ Time parsed successfully: {}", jam);
            } catch (Exception e) {
                logger.error("❌ Time format error: {}", e.getMessage());
                showAlert(Alert.AlertType.ERROR, 
                    "Format Jam Salah", 
                    "❌ Format jam tidak sesuai!\nGunakan format HH:mm\nContoh: 09:00 atau 14:30");
                tfJamJanji.requestFocus();
                return;
            }
            
            // ==================== STEP 4: CREATE LOCALDATETIME ====================
            LocalDateTime tanggalJanji = LocalDateTime.of(tanggal, jam);
            logger.info("✅ LocalDateTime created: {}", tanggalJanji);
            
            // ==================== STEP 5: CREATE APPOINTMENT OBJECT ====================
            Appointment apt = new Appointment();
            apt.setPasien(pasien);
            apt.setNamaDokter(namaDokter);
            apt.setTanggalJanji(tanggalJanji);
            apt.setKeluhan(keluhan);
            apt.setStatus(AppointmentStatus.PENDING);  // ⭐ Default PENDING
            apt.setNomorAntrean(0);                     // ⭐ Default 0 (akan di-generate saat ACC)
            
            logger.info("✅ Appointment object created");
            
            // ==================== STEP 6: SAVE TO DATABASE ====================
            logger.info("💾 Saving to database...");
            Appointment saved = appointmentRepository.save(apt);
            logger.info("✅ Saved successfully with ID: {}", saved.getId());
            
            // ==================== STEP 7: SHOW SUCCESS MESSAGE ====================
            String successMessage = String.format(
                "✅ Booking Berhasil Dibuat!\n\n" +
                "Pasien: %s\n" +
                "Dokter: %s\n" +
                "Tanggal: %s\n" +
                "Jam: %s\n" +
                "\nStatus: PENDING\n" +
                "(Menunggu persetujuan admin)",
                pasien.getFullName(),
                namaDokter,
                tanggalJanji.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                jam
            );
            
            showAlert(Alert.AlertType.INFORMATION, "Sukses", successMessage);
            
            // ==================== STEP 8: CLOSE FORM ====================
            closeForm();
            
        } catch (Exception e) {
            logger.error("❌ Submit Error: {}", e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, 
                "Error", 
                "❌ Gagal menyimpan booking:\n" + e.getMessage());
        }
    }

    /**
     * handleCancel() - Close dialog tanpa save
     */
    @FXML
    public void handleCancel() {
        logger.info("❌ Booking form cancelled by user");
        closeForm();
    }

    // ==================== HELPER METHODS ====================

    /**
     * Validasi semua field terisi
     */
    private boolean isFormValid() {
        boolean valid = true;
        
        if (cbPasien.getValue() == null) {
            logger.warn("⚠️ Pasien not selected");
            valid = false;
        }
        if (cbDoktor.getValue() == null) {
            logger.warn("⚠️ Dokter not selected");
            valid = false;
        }
        if (dpTanggalJanji.getValue() == null) {
            logger.warn("⚠️ Tanggal not selected");
            valid = false;
        }
        if (tfJamJanji.getText().trim().isEmpty()) {
            logger.warn("⚠️ Jam Janji is empty");
            valid = false;
        }
        if (taKeluhan.getText().trim().isEmpty()) {
            logger.warn("⚠️ Keluhan is empty");
            valid = false;
        }
        
        return valid;
    }

    /**
     * Show alert dialog
     */
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Close dialog form
     */
    private void closeForm() {
        try {
            if (btnCancel != null && btnCancel.getScene() != null) {
                Stage stage = (Stage) btnCancel.getScene().getWindow();
                stage.close();
                logger.info("✅ Dialog closed successfully");
            }
        } catch (Exception e) {
            logger.error("❌ Error closing dialog: {}", e.getMessage());
        }
    }
}
