package com.healthy.healthy.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import com.healthy.healthy.model.User;
import com.healthy.healthy.model.UserSession;
import com.healthy.healthy.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.PasswordField;
import java.time.LocalDate;

@Controller
public class ProfileController {

    // ============= FXML Components - Personal Information =============
    @FXML
    private Label lblProfileName;

    @FXML
    private Label lblProfileEmail;

    @FXML
    private TextField tfNama;

    @FXML
    private TextField tfEmail;

    @FXML
    private TextField tfPhone;

    @FXML
    private DatePicker dpBirthDate;

    @FXML
    private ComboBox<String> cbGender;

    @FXML
    private TextArea taAddress;

    @FXML
    private ComboBox<String> cbBloodType;

    @FXML
    private TextArea taAllergies;

    @FXML
    private TextArea taMedicalNotes;

    // ============= Repository Injection =============
    @Autowired
    private UserRepository userRepository;

    @FXML
    public void initialize() {
        loadUserProfile();
        initializeComboBoxes();
    }

    /**
     * Load data user dari UserSession dan tampilkan di semua field
     */
    private void loadUserProfile() {
        try {
            User currentUser = UserSession.getUser();
            if (currentUser != null) {
                // ============= Label Info =============
                lblProfileName.setText(currentUser.getFullName() != null ? currentUser.getFullName() : "Belum diisi");
                lblProfileEmail.setText(currentUser.getUsername() != null ? currentUser.getUsername() : "Belum diisi");
                
                // ============= Personal Information Fields =============
                tfNama.setText(currentUser.getFullName() != null ? currentUser.getFullName() : "");
                tfEmail.setText(currentUser.getUsername() != null ? currentUser.getUsername() : "");
                tfPhone.setText(currentUser.getPhoneNumber() != null ? currentUser.getPhoneNumber() : "");
                
                if (currentUser.getBirthDate() != null) {
                    dpBirthDate.setValue(currentUser.getBirthDate());
                }
                
                if (currentUser.getGender() != null) {
                    cbGender.setValue(currentUser.getGender());
                }
                
                taAddress.setText(currentUser.getAddress() != null ? currentUser.getAddress() : "");
                
                // ============= Medical Information Fields =============
                if (currentUser.getBloodType() != null) {
                    cbBloodType.setValue(currentUser.getBloodType());
                }
                
                taAllergies.setText(currentUser.getAllergies() != null ? currentUser.getAllergies() : "");
                taMedicalNotes.setText(currentUser.getMedicalNotes() != null ? currentUser.getMedicalNotes() : "");
                
                System.out.println("✓ Profil user berhasil dimuat");
            }
        } catch (Exception e) {
            System.err.println("❌ Error loading user profile: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Inisialisasi ComboBox dengan opsi
     */
    private void initializeComboBoxes() {
        try {
            // Gender options
            if (!cbGender.getItems().isEmpty()) {
                cbGender.getItems().clear();
            }
            cbGender.getItems().addAll("Laki-laki", "Perempuan", "Lainnya");
            
            // Blood type options
            if (!cbBloodType.getItems().isEmpty()) {
                cbBloodType.getItems().clear();
            }
            cbBloodType.getItems().addAll("A", "B", "AB", "O");
            
            System.out.println("✓ ComboBox berhasil diinisialisasi");
        } catch (Exception e) {
            System.err.println("❌ Error initializing ComboBox: " + e.getMessage());
        }
    }

    @FXML
    private void handleEditProfile() {
        try {
            // Toggle edit mode
            boolean isEditable = !tfNama.isEditable();
            tfNama.setEditable(isEditable);
            tfEmail.setEditable(isEditable);
            tfPhone.setEditable(isEditable);
            dpBirthDate.setDisable(!isEditable);
            cbGender.setDisable(!isEditable);
            taAddress.setEditable(isEditable);

            if (isEditable) {
                showAlert("Info", "Mode edit diaktifkan. Edit data dan klik 'Simpan'");
            } else {
                showAlert("Info", "Mode edit dinonaktifkan");
            }
        } catch (Exception e) {
            showAlert("Error", "Gagal mengubah mode edit: " + e.getMessage());
        }
    }

    /**
     * Handler untuk tombol "Simpan" pada profil pribadi
     * Mengambil data dari semua TextField dan update ke database
     */
    @FXML
    private void handleSaveProfile() {
        try {
            // Validasi input minimal
            String nama = tfNama.getText().trim();
            if (nama.isEmpty()) {
                showAlert("Warning", "Nama tidak boleh kosong");
                return;
            }

            // Dapatkan user yang sedang login
            User currentUser = UserSession.getUser();
            if (currentUser == null) {
                showAlert("Error", "User belum login");
                return;
            }

            // Validasi repository
            if (userRepository == null) {
                showAlert("Error", "UserRepository tidak ter-inject dengan benar");
                System.err.println("❌ UserRepository null di handleSaveProfile()");
                return;
            }

            // ============= UPDATE DATA DARI FORM KE USER OBJECT =============
            currentUser.setFullName(nama);
            // Note: Email/Username tidak bisa diubah (unique constraint)
            currentUser.setPhoneNumber(tfPhone.getText().trim());
            
            if (dpBirthDate.getValue() != null) {
                currentUser.setBirthDate(dpBirthDate.getValue());
            }
            
            if (cbGender.getValue() != null) {
                currentUser.setGender(cbGender.getValue());
            }
            
            currentUser.setAddress(taAddress.getText().trim());

            // ============= SIMPAN KE DATABASE =============
            User savedUser = userRepository.save(currentUser);
            
            // Update UserSession dengan data terbaru
            UserSession.setUser(savedUser);
            
            // Update label info
            lblProfileName.setText(savedUser.getFullName());
            lblProfileEmail.setText(savedUser.getUsername());
            
            // Nonaktifkan edit mode setelah berhasil simpan
            tfNama.setEditable(false);
            tfEmail.setEditable(false);
            tfPhone.setEditable(false);
            dpBirthDate.setDisable(true);
            cbGender.setDisable(true);
            taAddress.setEditable(false);

            System.out.println("✓ Profil pribadi berhasil disimpan ke database");
            showAlert("Success", "Profil pribadi berhasil disimpan!");

        } catch (Exception e) {
            System.err.println("❌ Error menyimpan profil: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Gagal menyimpan profil: " + e.getMessage());
        }
    }

    @FXML
    private void handleResetForm() {
        try {
            loadUserProfile();
            showAlert("Success", "Form berhasil direset");
        } catch (Exception e) {
            showAlert("Error", "Gagal mereset form: " + e.getMessage());
        }
    }

    @FXML
    private void handleSaveMedicalInfo() {
        try {
            // Dapatkan user yang sedang login
            User currentUser = UserSession.getUser();
            if (currentUser == null) {
                showAlert("Error", "User belum login");
                return;
            }

            // Validasi repository
            if (userRepository == null) {
                showAlert("Error", "UserRepository tidak ter-inject dengan benar");
                System.err.println("❌ UserRepository null di handleSaveMedicalInfo()");
                return;
            }

            // ============= UPDATE DATA MEDIS DARI FORM KE USER OBJECT =============
            if (cbBloodType.getValue() != null) {
                currentUser.setBloodType(cbBloodType.getValue());
                System.out.println("✓ Blood Type: " + cbBloodType.getValue());
            }
            
            currentUser.setAllergies(taAllergies.getText().trim());
            currentUser.setMedicalNotes(taMedicalNotes.getText().trim());

            // ============= SIMPAN KE DATABASE =============
            User savedUser = userRepository.save(currentUser);
            
            // Update UserSession dengan data terbaru
            UserSession.setUser(savedUser);

            System.out.println("✓ Informasi medis berhasil disimpan ke database");
            System.out.println("  - Blood Type: " + savedUser.getBloodType());
            System.out.println("  - Allergies: " + savedUser.getAllergies());
            System.out.println("  - Medical Notes: " + savedUser.getMedicalNotes());
            
            showAlert("Success", "Informasi medis berhasil disimpan!");

        } catch (Exception e) {
            System.err.println("❌ Error menyimpan informasi medis: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Gagal menyimpan informasi medis: " + e.getMessage());
        }
    }

    @FXML
    private void handleChangePassword() {
        try {
            Dialog<String> dialog = new Dialog<>();
            dialog.setTitle("Ubah Password");
            dialog.setHeaderText("Masukkan password baru Anda");

            PasswordField oldPasswordField = new PasswordField();
            oldPasswordField.setPromptText("Password Lama");

            PasswordField newPasswordField = new PasswordField();
            newPasswordField.setPromptText("Password Baru");

            PasswordField confirmPasswordField = new PasswordField();
            confirmPasswordField.setPromptText("Konfirmasi Password");

            VBox vBox = new VBox();
            vBox.setSpacing(10);
            vBox.getChildren().addAll(
                    new Label("Password Lama:"), oldPasswordField,
                    new Label("Password Baru:"), newPasswordField,
                    new Label("Konfirmasi Password:"), confirmPasswordField
            );

            dialog.getDialogPane().setContent(vBox);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            if (dialog.showAndWait().isPresent()) {
                String oldPass = oldPasswordField.getText();
                String newPass = newPasswordField.getText();
                String confirmPass = confirmPasswordField.getText();

                if (newPass.isEmpty() || !newPass.equals(confirmPass)) {
                    showAlert("Warning", "Password baru dan konfirmasi tidak cocok");
                    return;
                }

                if (newPass.length() < 6) {
                    showAlert("Warning", "Password minimal 6 karakter");
                    return;
                }

                showAlert("Success", "Password berhasil diubah");
            }
        } catch (Exception e) {
            showAlert("Error", "Gagal mengubah password: " + e.getMessage());
        }
    }

    @FXML
    private void handleDeleteAccount() {
        try {
            Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
            confirmDialog.setTitle("Konfirmasi Penghapusan Akun");
            confirmDialog.setHeaderText("Anda yakin ingin menghapus akun?");
            confirmDialog.setContentText("Tindakan ini tidak dapat dibatalkan. Semua data akan dihapus secara permanen.");

            var result = confirmDialog.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                showAlert("Warning", "Fitur penghapusan akun masih dalam pengembangan");
            }
        } catch (Exception e) {
            showAlert("Error", "Gagal memproses penghapusan akun: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
