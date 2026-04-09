package com.shieldhealthy.controller;

import com.shieldhealthy.config.SessionManager;
import com.shieldhealthy.config.StageManager;
import com.shieldhealthy.model.BloodType;
import com.shieldhealthy.model.User;
import com.shieldhealthy.service.UserService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ProfileController {

    @FXML private TextField fullNameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private ComboBox<BloodType> bloodTypeComboBox;
    @FXML private TextArea allergiesArea;
    @FXML private PasswordField oldPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmNewPasswordField;
    @FXML private Label profileInfoLabel;
    @FXML private Label passwordInfoLabel;

    @Autowired private UserService userService;
    @Autowired private SessionManager sessionManager;
    @Autowired private StageManager stageManager;

    @FXML
    public void initialize() {
        bloodTypeComboBox.setItems(FXCollections.observableArrayList(BloodType.values()));
        loadProfile();
    }

    private void loadProfile() {
        User user = sessionManager.getCurrentUser();
        if (user != null) {
            fullNameField.setText(user.getFullName());
            phoneField.setText(user.getPhone() != null ? user.getPhone() : "");
            emailField.setText(user.getEmail());
            emailField.setEditable(false);
            bloodTypeComboBox.setValue(user.getBloodType());
            allergiesArea.setText(user.getAllergies() != null ? user.getAllergies() : "");
        }
    }

    @FXML
    public void handleSaveProfile() {
        User user = sessionManager.getCurrentUser();
        String fullName = fullNameField.getText().trim();
        String phone = phoneField.getText().trim();
        BloodType bloodType = bloodTypeComboBox.getValue();
        String allergies = allergiesArea.getText().trim();

        if (fullName.isEmpty()) {
            profileInfoLabel.setText("Full name cannot be empty.");
            return;
        }

        try {
            User updated = userService.updateProfile(user.getId(), fullName, phone, bloodType, allergies);
            sessionManager.setCurrentUser(updated);
            profileInfoLabel.setStyle("-fx-text-fill: #28a745;");
            profileInfoLabel.setText("Profile updated successfully.");
        } catch (Exception e) {
            profileInfoLabel.setStyle("-fx-text-fill: #dc3545;");
            profileInfoLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void handleChangePassword() {
        String oldPass = oldPasswordField.getText();
        String newPass = newPasswordField.getText();
        String confirmPass = confirmNewPasswordField.getText();

        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            passwordInfoLabel.setText("Please fill all password fields.");
            return;
        }

        if (!newPass.equals(confirmPass)) {
            passwordInfoLabel.setText("New passwords do not match.");
            return;
        }

        if (newPass.length() < 6) {
            passwordInfoLabel.setText("Password must be at least 6 characters.");
            return;
        }

        try {
            userService.changePassword(sessionManager.getCurrentUser().getId(), oldPass, newPass);
            passwordInfoLabel.setStyle("-fx-text-fill: #28a745;");
            passwordInfoLabel.setText("Password changed successfully.");
            oldPasswordField.clear();
            newPasswordField.clear();
            confirmNewPasswordField.clear();
        } catch (Exception e) {
            passwordInfoLabel.setStyle("-fx-text-fill: #dc3545;");
            passwordInfoLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void handleBack() {
        stageManager.switchScene("dashboard");
    }
}
