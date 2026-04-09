package com.healthy.healthy.controller;

import com.healthy.healthy.HealthyApplication;
import com.healthy.healthy.model.User;
import com.healthy.healthy.model.UserSession;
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

@Component
public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;

    @Autowired
    private UserService userService;

    @FXML
    public void handleLogin() {
        String username = txtUsername.getText();
        String password = txtPassword.getText();

        User user = userService.login(username, password);

        if (user != null) {
            UserSession.setUser(user); // Simpan ke session
            System.out.println("Login Berhasil: " + user.getFullName());
            navigateToDashboard();
        } else {
            showError("Login Gagal", "Username atau Password salah!");
        }
    }

    @FXML
    public void handleRegister() {
        System.out.println("Fitur Register belum dibuat");
    }

    private void navigateToDashboard() {
        try {
            Stage stage = (Stage) txtUsername.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(new ClassPathResource("fxml/dashboard.fxml").getURL());
            loader.setControllerFactory(HealthyApplication.getContext()::getBean);
            Parent root = loader.load();
            
            // ✅ PENTING: Set proper scene dengan ukuran responsive
            Scene dashboardScene = new Scene(root, 1400, 800);
            dashboardScene.getStylesheets().add("css/modern_style.css");
            
            stage.setScene(dashboardScene);
            stage.setTitle("Shield Health Dashboard - Hospital Management");
            stage.setWidth(1400);
            stage.setHeight(800);
            stage.setMinWidth(1000);
            stage.setMinHeight(600);
            stage.setResizable(true); // Boleh di-resize untuk responsiveness
            stage.centerOnScreen();
            
        } catch (Exception e) {
            e.printStackTrace();
            showError("Error", "Gagal memuat Dashboard!");
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}