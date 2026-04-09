package com.healthy.healthy.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import org.springframework.stereotype.Component;

@Component
public class SplashController {
    @FXML private ProgressBar progressBar;
    @FXML private Label lblStatus;

    public void setProgress(double value) {
        progressBar.setProgress(value);
    }

    public void setStatus(String status) {
        lblStatus.setText(status);
    }
}