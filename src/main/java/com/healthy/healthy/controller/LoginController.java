package com.healthy.healthy.controller;

import com.healthy.healthy.HealthyApplication;
import com.healthy.healthy.model.User;
import com.healthy.healthy.model.UserSession;
import com.healthy.healthy.repository.UserRepository;
import com.healthy.healthy.service.UserService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @FXML
    public void handleLogin() {
        String username = txtUsername.getText();
        String password = txtPassword.getText();

        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            showError("Input Error", "Username dan Password tidak boleh kosong!");
            return;
        }

        User authenticatedUser = userService.login(username, password);
        
        if (authenticatedUser == null) {
            showError("Autentikasi Gagal", "Username atau Password salah!");
            return;
        }

        Optional<User> userOpt = userRepository.findByUsername(username);
        if (!userOpt.isPresent()) {
            showError("Database Error", "User tidak ditemukan di database!");
            return;
        }

        User user = userOpt.get();
        UserSession.setUser(user);
        
        System.out.println("✅ Login Berhasil: " + user.getFullName() + " | Role: " + user.getRole());

        // Jalankan navigasi
        navigateByRole(user);
    }

    private void navigateByRole(User user) {
        String role = user.getRole();
        String fxmlPath;

        // ✅ PERBAIKAN: Logika percabangan 3 Role
        if (role != null && role.equalsIgnoreCase("ADMIN")) {
            fxmlPath = "fxml/admin_dashboard.fxml";
            System.out.println("📋 Navigasi ke Admin Dashboard");
        } 
        else if (role != null && role.equalsIgnoreCase("DOCTOR")) {
            fxmlPath = "fxml/doctor_dashboard.fxml"; // Jalur untuk Dokter
            System.out.println("📋 Navigasi ke Doctor Dashboard");
        } 
        else {
            fxmlPath = "fxml/dashboard.fxml"; // Jalur untuk Pasien
            System.out.println("📋 Navigasi ke Patient Dashboard");
        }

        navigateToDashboard(fxmlPath);
    }

    private void navigateToDashboard(String fxmlPath) {
        try {
            Stage stage = (Stage) txtUsername.getScene().getWindow();
            ClassPathResource resource = new ClassPathResource(fxmlPath);
            
            if (!resource.exists()) {
                showError("File FXML Tidak Ditemukan", "File FXML '" + fxmlPath + "' tidak ditemukan!");
                return;
            }

            FXMLLoader loader = new FXMLLoader(resource.getURL());
            loader.setControllerFactory(HealthyApplication.getContext()::getBean);
            Parent root = loader.load();
            
            Scene dashboardScene = new Scene(root, 1400, 800);
            if (getClass().getResource("/css/modern_style.css") != null) {
                dashboardScene.getStylesheets().add("css/modern_style.css");
            }
            
            stage.setScene(dashboardScene);
            stage.setTitle("Shield Health - Hospital Management System");
            stage.centerOnScreen();
            
            System.out.println("✅ Scene berhasil diperbarui ke: " + fxmlPath);
            
        } catch (Exception e) {
            System.err.println("❌ Error navigasi: " + e.getMessage());
            showError("Navigation Error", "Terjadi kesalahan: " + e.getMessage());
        }
    }

    @FXML
    public void handleRegister() {
        // Feature belum diimplementasi - show info dialog
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Fitur Registrasi");
        alert.setHeaderText("Pendaftaran Akun Baru");
        alert.setContentText("Fitur registrasi akun baru sedang dalam pengembangan.\n\n" +
                "Mohon hubungi admin untuk membuat akun baru.\n" +
                "Administrator: ext. 100");
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}