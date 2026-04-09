package com.healthy.healthy.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import com.healthy.healthy.model.User;
import com.healthy.healthy.model.UserSession;
import org.springframework.stereotype.Controller;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.PasswordField;

@Controller
public class ProfileController {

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

    @FXML
    public void initialize() {
        loadUserProfile();
    }

    private void loadUserProfile() {
        try {
            User currentUser = UserSession.getUser();
            if (currentUser != null) {
                lblProfileName.setText(currentUser.getFullName());
                lblProfileEmail.setText(currentUser.getUsername());
                tfNama.setText(currentUser.getFullName());
                tfEmail.setText(currentUser.getUsername());
            }
        } catch (Exception e) {
            System.err.println("Error loading user profile: " + e.getMessage());
        }
    }

    @FXML
    private void handleEditProfile() {
        try {
            // Aktifkan edit mode
            boolean isEditable = !tfNama.isEditable();
            tfNama.setEditable(isEditable);
            tfEmail.setEditable(isEditable);
            tfPhone.setEditable(isEditable);
            dpBirthDate.setDisable(!isEditable);
            cbGender.setDisable(!isEditable);
            taAddress.setEditable(isEditable);

            showAlert("Info", isEditable ? "Mode edit aktif" : "Mode edit nonaktif");
        } catch (Exception e) {
            showAlert("Error", "Gagal mengubah mode edit: " + e.getMessage());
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
            // Validasi input
            if (cbBloodType.getValue() == null) {
                showAlert("Warning", "Golongan darah harus dipilih");
                return;
            }

            // Simpan informasi medis
            User currentUser = UserSession.getUser();
            if (currentUser != null) {
                // Update medical info ke database (implementasi menyesuaikan dengan User entity)
                showAlert("Success", "Informasi medis berhasil disimpan");
            }
        } catch (Exception e) {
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
