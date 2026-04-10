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

        // ✅ Step 1: Validasi input
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            showError("Input Error", "Username dan Password tidak boleh kosong!");
            return;
        }

        // ✅ Step 2: Autentikasi user  
        User authenticatedUser = userService.login(username, password);
        
        if (authenticatedUser == null) {
            showError("Autentikasi Gagal", "Username atau Password salah!");
            return;
        }

        // ✅ Step 3: Ambil objek User lengkap dari database
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (!userOpt.isPresent()) {
            showError("Database Error", "User tidak ditemukan di database setelah autentikasi!");
            return;
        }

        User user = userOpt.get();

        // ✅ Step 4: Simpan User ke dalam UserSession
        UserSession.setUser(user);
        System.out.println("✅ Login Berhasil: " + user.getFullName() + " | Role: " + user.getRole());

        // ✅ Step 5: Navigasi berdasarkan role user
        navigateByRole(user);
    }

    @FXML
    public void handleRegister() {
        System.out.println("Fitur Register belum dibuat");
    }

    /**
     * ✅ Navigasi berdasarkan role user
     * - ADMIN -> admin_dashboard.fxml
     * - PATIENT atau role lainnya -> dashboard.fxml
     */
    private void navigateByRole(User user) {
        String role = user.getRole();
        String fxmlPath;

        // Tentukan path FXML berdasarkan role
        if (role != null && role.equalsIgnoreCase("ADMIN")) {
            fxmlPath = "fxml/admin_dashboard.fxml";
            System.out.println("📋 Navigasi ke Admin Dashboard");
        } else {
            // Default untuk PATIENT atau role lainnya
            fxmlPath = "fxml/dashboard.fxml";
            System.out.println("📋 Navigasi ke Patient Dashboard");
        }

        // Lakukan navigasi dengan error handling
        navigateToDashboard(fxmlPath);
    }

    /**
     * ✅ Navigasi ke dashboard dengan error handling
     * @param fxmlPath Path ke file FXML yang ingin dimuat
     */
    private void navigateToDashboard(String fxmlPath) {
        try {
            // ✅ Dapatkan Stage yang sedang aktif dari current window
            Stage stage = (Stage) txtUsername.getScene().getWindow();
            
            // ✅ Coba muat FXML dengan klasspath resource
            ClassPathResource resource = new ClassPathResource(fxmlPath);
            if (!resource.exists()) {
                showError("File FXML Tidak Ditemukan", 
                    "File FXML '" + fxmlPath + "' tidak ditemukan di resources!");
                System.err.println("❌ FXML tidak ditemukan: " + fxmlPath);
                return;
            }

            // ✅ Load FXML dengan FXMLLoader
            FXMLLoader loader = new FXMLLoader(resource.getURL());
            loader.setControllerFactory(HealthyApplication.getContext()::getBean);
            Parent root = loader.load();
            
            // ✅ Buat Scene baru dengan ukuran responsive
            Scene dashboardScene = new Scene(root, 1400, 800);
            dashboardScene.getStylesheets().add("css/modern_style.css");
            
            // ✅ Set Scene ke Stage yang aktif
            stage.setScene(dashboardScene);
            stage.setTitle("Shield Health - Hospital Management System");
            stage.setWidth(1400);
            stage.setHeight(800);
            stage.setMinWidth(1000);
            stage.setMinHeight(600);
            stage.setResizable(true);
            stage.centerOnScreen();
            
            System.out.println("✅ Scene berhasil diperbarui untuk: " + fxmlPath);
            
        } catch (java.io.IOException e) {
            System.err.println("❌ Error loading FXML: " + e.getMessage());
            showError("FXML Loading Error", 
                "Gagal memuat file FXML.\nError: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Error tidak terduga saat navigasi: " + e.getMessage());
            showError("Navigation Error", 
                "Terjadi kesalahan saat melakukan navigasi.\nError: " + e.getMessage());
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        System.err.println("⚠️ [" + title + "] " + message);
    }
}