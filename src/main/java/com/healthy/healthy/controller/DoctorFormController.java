package com.healthy.healthy.controller;

import com.healthy.healthy.model.User;
import com.healthy.healthy.repository.UserRepository;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Controller untuk Doctor Form Dialog (doctor_form.fxml)
 * 
 * Features:
 * - Input data dokter: Nama, Spesialisasi, SIP Number, Username, Password, Experience Years
 * - ComboBox untuk Specialization selection
 * - Validasi input
 * - Save dokter ke database
 * 
 * Author: Shield Health Development Team
 * Date: April 12, 2026
 */
@Component
public class DoctorFormController {

    private static final Logger logger = LoggerFactory.getLogger(DoctorFormController.class);

    // ==================== DEPENDENCY INJECTION ====================
    private final UserRepository userRepository;

    // ==================== FXML COMPONENTS ====================
    @FXML private TextField tfFullName;
    @FXML private TextField tfUsername;
    @FXML private TextField tfSipNumber;
    @FXML private TextField tfPhoneNumber;
    @FXML private ComboBox<String> cbSpecialization;
    @FXML private Spinner<Integer> spExperienceYears;
    @FXML private PasswordField pfPassword;
    @FXML private PasswordField pfPasswordConfirm;
    @FXML private ComboBox<String> cbStatus;
    @FXML private Button btnSave;
    @FXML private Button btnCancel;

    // ==================== STATE ====================
    private boolean saved = false;
    
    // Specializations list
    private static final ObservableList<String> SPECIALIZATIONS = FXCollections.observableArrayList(
        "Umum",
        "Gigi",
        "Spesialis Anak",
        "Spesialis Mata",
        "Spesialis THT",
        "Spesialis Jantung",
        "Spesialis Kulit",
        "Spesialis Syaraf"
    );

    // ==================== CONSTRUCTOR ====================
    public DoctorFormController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ==================== INITIALIZATION ====================
    @FXML
    public void initialize() {
        logger.info("🚀 Initializing Doctor Form Controller");
        
        Platform.runLater(() -> {
            try {
                // Setup ComboBox options
                setupSpecializationComboBox();
                setupStatusComboBox();
                setupExperienceSpinner();
                
                // Setup button handlers
                if (btnSave != null) {
                    btnSave.setOnAction(event -> handleSaveDoctor());
                }
                if (btnCancel != null) {
                    btnCancel.setOnAction(event -> handleCancel());
                }
                
                logger.info("✅ Doctor Form Controller initialized successfully");
                
            } catch (Exception e) {
                logger.error("❌ Error during initialization: {}", e.getMessage());
                e.printStackTrace();
            }
        });
    }

    // ==================== SETUP METHODS ====================

    private void setupSpecializationComboBox() {
        if (cbSpecialization != null) {
            cbSpecialization.setItems(SPECIALIZATIONS);
            cbSpecialization.setValue("Umum");  // Default value
        }
    }

    private void setupStatusComboBox() {
        if (cbStatus != null) {
            ObservableList<String> statuses = FXCollections.observableArrayList("ACTIVE", "INACTIVE");
            cbStatus.setItems(statuses);
            cbStatus.setValue("ACTIVE");  // Default value
        }
    }

    private void setupExperienceSpinner() {
        if (spExperienceYears != null) {
            SpinnerValueFactory<Integer> valueFactory = 
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 50, 0);
            spExperienceYears.setValueFactory(valueFactory);
        }
    }

    // ==================== SAVE DOCTOR ====================

    @FXML
    private void handleSaveDoctor() {
        try {
            logger.info("💾 Attempting to save doctor...");
            
            // ==================== VALIDATION ====================
            
            // Validasi nama
            String fullName = tfFullName.getText().trim();
            if (fullName.isEmpty()) {
                showError("Validasi Error", "Nama lengkap tidak boleh kosong!");
                tfFullName.requestFocus();
                return;
            }
            
            // Validasi username
            String username = tfUsername.getText().trim();
            if (username.isEmpty()) {
                showError("Validasi Error", "Username tidak boleh kosong!");
                tfUsername.requestFocus();
                return;
            }
            
            if (userRepository.findByUsername(username).isPresent()) {
                showError("Validasi Error", "Username '" + username + "' sudah digunakan!");
                tfUsername.requestFocus();
                return;
            }
            
            // Validasi SIP Number
            String sipNumber = tfSipNumber.getText().trim();
            if (sipNumber.isEmpty()) {
                showError("Validasi Error", "Nomor SIP tidak boleh kosong!");
                tfSipNumber.requestFocus();
                return;
            }
            
            // Validasi spesialisasi
            if (cbSpecialization.getValue() == null) {
                showError("Validasi Error", "Pilih spesialisasi dokter!");
                cbSpecialization.requestFocus();
                return;
            }
            
            // Validasi password
            String password = pfPassword.getText();
            if (password.length() < 3) {
                showError("Validasi Error", "Password minimal 3 karakter!");
                pfPassword.requestFocus();
                return;
            }
            
            // Validasi confirm password
            if (!password.equals(pfPasswordConfirm.getText())) {
                showError("Validasi Error", "Password dan Konfirmasi Password tidak sama!");
                pfPasswordConfirm.requestFocus();
                return;
            }
            
            // ==================== CREATE DOCTOR ====================
            User newDoctor = new User();
            newDoctor.setFullName(fullName);
            newDoctor.setUsername(username);
            newDoctor.setPassword(password);
            newDoctor.setPhoneNumber(tfPhoneNumber.getText());
            newDoctor.setSpecialization(cbSpecialization.getValue());
            newDoctor.setSipNumber(sipNumber);
            newDoctor.setStatus(cbStatus.getValue());
            newDoctor.setExperienceYears(spExperienceYears.getValue());
            newDoctor.setRole("DOCTOR");
            
            logger.info("📝 Creating new doctor: {} ({})", fullName, cbSpecialization.getValue());
            
            // ==================== SAVE TO DATABASE ====================
            User savedDoctor = userRepository.save(newDoctor);
            
            logger.info("✅ Doctor saved successfully with ID: {}", savedDoctor.getId());
            
            saved = true;
            showInfo("Success", "Dokter '" + fullName + "' berhasil ditambahkan");
            
            closeDialog();
            
        } catch (Exception e) {
            logger.error("❌ Error saving doctor: {}", e.getMessage());
            e.printStackTrace();
            showError("Error", "Gagal menyimpan dokter.\nError: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        logger.info("❌ Doctor form cancelled");
        saved = false;
        closeDialog();
    }

    // ==================== UTILITY METHODS ====================

    private void closeDialog() {
        try {
            Stage stage = (Stage) btnCancel.getScene().getWindow();
            stage.close();
        } catch (Exception e) {
            logger.error("❌ Error closing dialog: {}", e.getMessage());
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public boolean isSaved() {
        return saved;
    }
}
