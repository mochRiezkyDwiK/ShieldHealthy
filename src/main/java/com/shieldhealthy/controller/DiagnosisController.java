package com.shieldhealthy.controller;

import com.shieldhealthy.config.SessionManager;
import com.shieldhealthy.config.StageManager;
import com.shieldhealthy.model.Diagnosis;
import com.shieldhealthy.service.DiagnosisService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class DiagnosisController {

    @FXML private TableView<Diagnosis> diagnosisTable;
    @FXML private TableColumn<Diagnosis, String> dateColumn;
    @FXML private TableColumn<Diagnosis, String> doctorColumn;
    @FXML private TableColumn<Diagnosis, String> diagnosisColumn;
    @FXML private TableColumn<Diagnosis, String> prescriptionColumn;
    @FXML private TextArea detailArea;

    @Autowired private DiagnosisService diagnosisService;
    @Autowired private SessionManager sessionManager;
    @Autowired private StageManager stageManager;

    @FXML
    public void initialize() {
        setupTableColumns();
        loadDiagnoses();

        diagnosisTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                showDetail(newVal);
            }
        });
    }

    private void setupTableColumns() {
        dateColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getDiagnosedAt() != null
                        ? data.getValue().getDiagnosedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                        : ""));
        doctorColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getDoctor() != null
                        ? data.getValue().getDoctor().toString()
                        : ""));
        diagnosisColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getDiagnosis()));
        prescriptionColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getPrescription()));
    }

    private void loadDiagnoses() {
        List<Diagnosis> diagnoses = diagnosisService.getDiagnosisHistory(sessionManager.getCurrentUser());
        diagnosisTable.setItems(FXCollections.observableArrayList(diagnoses));
    }

    private void showDetail(Diagnosis d) {
        StringBuilder sb = new StringBuilder();
        sb.append("Date: ").append(d.getDiagnosedAt() != null ? d.getDiagnosedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "N/A").append("\n");
        sb.append("Doctor: ").append(d.getDoctor() != null ? d.getDoctor().toString() : "N/A").append("\n\n");
        sb.append("Symptoms:\n").append(d.getSymptoms()).append("\n\n");
        sb.append("Diagnosis:\n").append(d.getDiagnosis()).append("\n\n");
        sb.append("Prescription:\n").append(d.getPrescription()).append("\n\n");
        if (d.getNotes() != null && !d.getNotes().isEmpty()) {
            sb.append("Notes:\n").append(d.getNotes());
        }
        detailArea.setText(sb.toString());
    }

    @FXML
    public void handleBack() {
        stageManager.switchScene("dashboard");
    }
}
