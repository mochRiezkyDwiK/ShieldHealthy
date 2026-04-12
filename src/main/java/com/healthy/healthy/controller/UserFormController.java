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
 * Controller untuk User Form Dialog (user_form.fxml)
 * 
 * Features:
 * - Input data user: Nama, Username, Email, Password
 * - ComboBox untuk Role selection
 * - Validasi: Username tidak kosong, Password minimal 3 karakter
 * - Save ke database menggunakan userRepository
 * - Callback ke parent controller untuk refresh tabel
 * 
 * Author: Shield Health Development Team
 * Date: April 12, 2026
 */
@Component
public class UserFormController {

    private static final Logger logger = LoggerFactory.getLogger(UserFormController.class);

    // ==================== DEPENDENCY INJECTION ====================
    private final UserRepository userRepository;

    // ==================== FXML COMPONENTS ====================
    @FXML private TextField tfFullName;
    @FXML private TextField tfUsername;
    @FXML private TextField tfPhoneNumber;
    @FXML private PasswordField pfPassword;
    @FXML private PasswordField pfPasswordConfirm;
    @FXML private ComboBox<String> cbRole;
    @FXML private Button btnSave;
    @FXML private Button btnCancel;

    // ==================== STATE ====================
    private boolean saved = false;

    // ==================== CONSTRUCTOR ====================
    /**
     * Constructor dengan Dependency Injection
     */
    public UserFormController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ==================== INITIALIZATION ====================
    /**
     * ✅ Initialize dipanggil otomatis saat FXML di-load
     */
    @FXML
    public void initialize() {
        logger.info("🚀 Initializing User Form Controller");
        
        Platform.runLater(() -> {
            try {
                // ✅ Setup ComboBox untuk Role
                setupRoleComboBox();
                
                // ✅ Setup button handlers
                if (btnSave != null) {
                    btnSave.setOnAction(event -> handleSaveUser());
                }
                if (btnCancel != null) {
                    btnCancel.setOnAction(event -> handleCancel());
                }
                
                logger.info("✅ User Form Controller initialized successfully");
                
            } catch (Exception e) {
                logger.error("❌ Error during initialization: {}", e.getMessage());
                e.printStackTrace();
            }
        });
    }

    // ==================== SETUP METHODS ====================

    /**
     * ✅ Setup ComboBox untuk Role dengan options: ADMIN, DOCTOR, PATIENT
     */
    private void setupRoleComboBox() {
        try {
            if (cbRole != null) {
                ObservableList<String> roles = FXCollections.observableArrayList(
                    "ADMIN", "DOCTOR", "PATIENT"
                );
                cbRole.setItems(roles);
                cbRole.setValue("PATIENT");  // Default role
                logger.info("✅ Role ComboBox setup completed");
            }
        } catch (Exception e) {
            logger.error("❌ Error setting up role combo box: {}", e.getMessage());
        }
    }

    // ==================== SAVE USER ====================

    /**
     * ✅ Handler untuk tombol "Simpan"
     * 
     * Validasi:
     * 1. Username tidak boleh kosong
     * 2. Password minimal 3 karakter
     * 3. Password dan Confirm Password harus sama
     * 4. Nama tidak boleh kosong
     * 
     * Jika validasi lolos:
     * - Buat objek User baru
     * - Save ke database dengan userRepository.save()
     * - Set flag saved = true
     * - Tutup dialog (Stage)
     */
    @FXML
    private void handleSaveUser() {
        try {
            logger.info("💾 Attempting to save user...");
            
            // ==================== VALIDATION ====================
            
            // ✅ Validasi: Username tidak kosong
            String username = tfUsername.getText().trim();
            if (username.isEmpty()) {
                showError("Validasi Error", "Username tidak boleh kosong!");
                tfUsername.requestFocus();
                return;
            }
            
            // ✅ Validasi: Username belum digunakan
            if (userRepository.findByUsername(username).isPresent()) {
                showError("Validasi Error", "Username '" + username + "' sudah digunakan!");
                tfUsername.requestFocus();
                return;
            }
            
            // ✅ Validasi: Password minimal 3 karakter
            String password = pfPassword.getText();
            if (password.length() < 3) {
                showError("Validasi Error", "Password minimal 3 karakter!");
                pfPassword.requestFocus();
                return;
            }
            
            // ✅ Validasi: Password dan Confirm Password sama
            String passwordConfirm = pfPasswordConfirm.getText();
            if (!password.equals(passwordConfirm)) {
                showError("Validasi Error", "Password dan Konfirmasi Password tidak sama!");
                pfPasswordConfirm.requestFocus();
                return;
            }
            
            // ✅ Validasi: Nama tidak kosong
            String fullName = tfFullName.getText().trim();
            if (fullName.isEmpty()) {
                showError("Validasi Error", "Nama lengkap tidak boleh kosong!");
                tfFullName.requestFocus();
                return;
            }
            
            // ==================== CREATE USER ====================
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setPassword(password);  // NOTE: Di production, encrypt password dengan BCrypt!
            newUser.setFullName(fullName);
            newUser.setPhoneNumber(tfPhoneNumber.getText());
            newUser.setRole(cbRole.getValue());
            
            logger.info("📝 Creating new user with username: {}", username);
            
            // ==================== SAVE TO DATABASE ====================
            User savedUser = userRepository.save(newUser);
            
            logger.info("✅ User saved successfully with ID: {}", savedUser.getId());
            
            // ✅ Set flag dan show success message
            saved = true;
            showInfo("Success", "User '" + fullName + "' berhasil dibuat dengan role: " + cbRole.getValue());
            
            // ✅ Close dialog
            closeDialog();
            
        } catch (Exception e) {
            logger.error("❌ Error saving user: {}", e.getMessage());
            e.printStackTrace();
            showError("Error", "Gagal menyimpan user.\nError: " + e.getMessage());
        }
    }

    /**
     * ✅ Handler untuk tombol "Batal"
     * Tutup dialog tanpa menyimpan
     */
    @FXML
    private void handleCancel() {
        logger.info("❌ User form cancelled");
        saved = false;
        closeDialog();
    }

    // ==================== UTILITY METHODS ====================

    /**
     * ✅ Close dialog (close Stage)
     */
    private void closeDialog() {
        try {
            Stage stage = (Stage) btnCancel.getScene().getWindow();
            stage.close();
        } catch (Exception e) {
            logger.error("❌ Error closing dialog: {}", e.getMessage());
        }
    }

    /**
     * ✅ Show error alert
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        logger.warn("⚠️ [{}] {}", title, message);
    }

    /**
     * ✅ Show info alert
     */
    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        logger.info("ℹ️ [{}] {}", title, message);
    }

    // ==================== GETTERS ====================

    /**
     * ✅ Getter untuk flag isSaved
     * Digunakan oleh parent controller untuk tahu apakah user berhasil disimpan
     */
    public boolean isSaved() {
        return saved;
    }
}
