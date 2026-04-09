package com.shieldhealthy.controller;

import com.shieldhealthy.config.SessionManager;
import com.shieldhealthy.config.StageManager;
import com.shieldhealthy.model.User;
import com.shieldhealthy.service.UserService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Hyperlink registerLink;
    @FXML private Label errorLabel;

    @Autowired private UserService userService;
    @Autowired private SessionManager sessionManager;
    @Autowired private StageManager stageManager;

    @FXML
    public void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter email and password.");
            return;
        }

        Optional<User> userOpt = userService.login(email, password);
        if (userOpt.isPresent()) {
            sessionManager.setCurrentUser(userOpt.get());
            stageManager.switchScene("dashboard");
        } else {
            errorLabel.setText("Invalid email or password.");
        }
    }

    @FXML
    public void handleRegister() {
        stageManager.switchScene("register");
    }
}
