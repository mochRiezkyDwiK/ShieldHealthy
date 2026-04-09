package com.shieldhealthy.controller;

import com.shieldhealthy.config.SessionManager;
import com.shieldhealthy.config.StageManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DashboardController {

    @FXML private Label welcomeLabel;

    @Autowired private SessionManager sessionManager;
    @Autowired private StageManager stageManager;

    @FXML
    public void initialize() {
        if (sessionManager.getCurrentUser() != null) {
            welcomeLabel.setText("Welcome, " + sessionManager.getCurrentUser().getFullName() + "!");
        }
    }

    @FXML
    public void handleAppointments() {
        stageManager.switchScene("appointment");
    }

    @FXML
    public void handleMedicalHistory() {
        stageManager.switchScene("diagnosis");
    }

    @FXML
    public void handlePayments() {
        stageManager.switchScene("payment");
    }

    @FXML
    public void handleProfile() {
        stageManager.switchScene("profile");
    }

    @FXML
    public void handleLogout() {
        sessionManager.clearSession();
        stageManager.switchScene("login");
    }
}
