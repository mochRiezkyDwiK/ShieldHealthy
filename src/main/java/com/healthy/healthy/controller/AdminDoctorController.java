package com.healthy.healthy.controller;

import com.healthy.healthy.HealthyApplication;
import com.healthy.healthy.model.User;
import com.healthy.healthy.repository.UserRepository;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;

/**
 * Controller untuk Manajemen Dokter di Admin Panel
 * 
 * Features:
 * - Load data dokter dari database (role = DOCTOR)
 * - CellValueFactory untuk auto-binding kolom
 * - Tambah dokter baru dengan doctor_form.fxml dialog
 * - Filter berdasarkan specialization (Umum, Gigi, Spesialis Anak, dll)
 * - Real-time statistik: Total Dokter, Aktif, Tidak Aktif
 * 
 * Author: Shield Health Development Team
 * Date: April 12, 2026
 */
@Component
public class AdminDoctorController {

    private static final Logger logger = LoggerFactory.getLogger(AdminDoctorController.class);

    // ==================== DEPENDENCY INJECTION ====================
    private final UserRepository userRepository;

    // ==================== FXML COMPONENTS ====================
    // Statistics
    @FXML private Label lblTotalDoctor;
    @FXML private Label lblActiveDoctor;
    @FXML private Label lblInactiveDoctor;
    
    // Search & Filter
    @FXML private TextField tfSearchDoctor;
    @FXML private ComboBox<String> cbFilterSpecialization;
    @FXML private ComboBox<String> cbFilterStatus;
    
    // Table
    @FXML private TableView<User> tableDoctor;
    @FXML private TableColumn<User, Long> colId;
    @FXML private TableColumn<User, String> colNama;
    @FXML private TableColumn<User, String> colSpecialization;
    @FXML private TableColumn<User, String> colSipNumber;
    @FXML private TableColumn<User, String> colStatus;
    @FXML private TableColumn<User, Integer> colExperience;
    @FXML private TableColumn<User, Void> colAksi;
    
    // Buttons
    @FXML private Button btnAddNewDoctor;
    
    @FXML private Label lblDoctorCount;

    private ObservableList<User> doctorList = FXCollections.observableArrayList();
    
    // List of specializations
    private static final ObservableList<String> SPECIALIZATIONS = FXCollections.observableArrayList(
        "Umum",
        "Gigi",
        "Spesialis Anak",
        "Spesialis Mata",
        "Spesialis THT",
        "Spesialis Jantung",
        "Spesialis Kulit",
        "Spesialis Syaraf"
    );

    // ==================== CONSTRUCTOR ====================
    /**
     * Constructor dengan Dependency Injection
     */
    public AdminDoctorController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ==================== INITIALIZATION ====================
    /**
     * ✅ Initialize dipanggil otomatis saat FXML di-load
     * 
     * Setup:
     * 1. Load statistik dokter dari database
     * 2. Setup CellValueFactory untuk auto-binding kolom
     * 3. Setup tombol "Tambah Dokter Baru"
     * 4. Load data dokter dari database ke TableView
     * 5. Setup filter ComboBox
     */
    @FXML
    public void initialize() {
        logger.info("🚀 Initializing Admin Doctor Controller");
        
        Platform.runLater(() -> {
            try {
                // ✅ STEP 1: Load statistik dari database
                loadDoctorStatistics();
                
                // ✅ STEP 2: Setup CellValueFactory
                setupTableColumns();
                
                // ✅ STEP 3: Setup button "Tambah Dokter"
                if (btnAddNewDoctor != null) {
                    btnAddNewDoctor.setOnAction(event -> handleAddNewDoctor());
                    logger.info("✅ Tombol 'Tambah Dokter' berhasil di-setup");
                }
                
                // ✅ STEP 4: Load data dokter
                loadDoctorData();
                
                // ✅ STEP 5: Setup filter options
                setupFilterOptions();
                
                logger.info("✅ Admin Doctor Controller initialized successfully");
                
            } catch (Exception e) {
                logger.error("❌ Error during initialization: {}", e.getMessage());
                e.printStackTrace();
            }
        });
    }

    // ==================== STATISTICS ====================

    /**
     * ✅ Load statistik dokter dari database ke Labels
     * 
     * Queries:
     * - lblTotalDoctor: SELECT COUNT(*) FROM users WHERE role='DOCTOR'
     * - lblActiveDoctor: SELECT COUNT(*) FROM users WHERE role='DOCTOR' AND status='ACTIVE'
     * - lblInactiveDoctor: SELECT COUNT(*) FROM users WHERE role='DOCTOR' AND status='INACTIVE'
     */
    private void loadDoctorStatistics() {
        try {
            logger.info("📊 Loading doctor statistics from database...");
            
            // ✅ Total Dokter
            long totalDoctors = userRepository.countByRole("DOCTOR");
            if (lblTotalDoctor != null) {
                lblTotalDoctor.setText(String.valueOf(totalDoctors));
            }
            logger.info("✅ Total Doctors: {}", totalDoctors);
            
            // ✅ Dokter Aktif
            long activeDoctors = userRepository.countByRoleAndStatus("DOCTOR", "ACTIVE");
            if (lblActiveDoctor != null) {
                lblActiveDoctor.setText(String.valueOf(activeDoctors));
            }
            logger.info("✅ Active Doctors: {}", activeDoctors);
            
            // ✅ Dokter Tidak Aktif
            long inactiveDoctors = totalDoctors - activeDoctors;
            if (lblInactiveDoctor != null) {
                lblInactiveDoctor.setText(String.valueOf(inactiveDoctors));
            }
            logger.info("✅ Inactive Doctors: {}", inactiveDoctors);
            
        } catch (Exception e) {
            logger.error("❌ Error loading doctor statistics: {}", e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================== TABLE SETUP ====================

    /**
     * ✅ Setup CellValueFactory untuk binding kolom ke User fields
     */
    private void setupTableColumns() {
        try {
            logger.info("📊 Setting up TableColumn CellValueFactory...");
            
            // ID
            if (colId != null) {
                colId.setCellValueFactory(new PropertyValueFactory<>("id"));
            }
            
            // Nama
            if (colNama != null) {
                colNama.setCellValueFactory(new PropertyValueFactory<>("fullName"));
            }
            
            // Spesialisasi
            if (colSpecialization != null) {
                colSpecialization.setCellValueFactory(new PropertyValueFactory<>("specialization"));
            }
            
            // SIP Number
            if (colSipNumber != null) {
                colSipNumber.setCellValueFactory(new PropertyValueFactory<>("sipNumber"));
            }
            
            // Status (dengan badge style)
            if (colStatus != null) {
                colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
                colStatus.setCellFactory(column -> new TableCell<User, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                            setStyle("");
                        } else {
                            setText(item);
                            if ("ACTIVE".equals(item)) {
                                setStyle("-fx-text-fill: #10B981; -fx-font-weight: bold;");
                            } else {
                                setStyle("-fx-text-fill: #EF4444; -fx-font-weight: bold;");
                            }
                        }
                    }
                });
            }
            
            // Experience (Tahun Pengalaman)
            if (colExperience != null) {
                colExperience.setCellValueFactory(new PropertyValueFactory<>("experienceYears"));
            }
            
            // Aksi (Edit & Delete buttons)
            if (colAksi != null) {
                colAksi.setCellFactory(param -> new TableCell<User, Void>() {
                    private final Button btnEdit = new Button("✏️ Edit");
                    private final Button btnDelete = new Button("🗑️ Delete");
                    
                    {
                        btnEdit.setStyle("-fx-font-size: 10; -fx-padding: 5 10;");
                        btnDelete.setStyle("-fx-font-size: 10; -fx-padding: 5 10; -fx-text-fill: #EF4444;");
                        
                        btnEdit.setOnAction(event -> {
                            User doctor = getTableView().getItems().get(getIndex());
                            handleEditDoctor(doctor);
                        });
                        
                        btnDelete.setOnAction(event -> {
                            User doctor = getTableView().getItems().get(getIndex());
                            handleDeleteDoctor(doctor);
                        });
                    }
                    
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(new javafx.scene.layout.HBox(5, btnEdit, btnDelete));
                        }
                    }
                });
            }
            
            logger.info("✅ TableColumn CellValueFactory setup completed");
            
        } catch (Exception e) {
            logger.error("❌ Error setting up table columns: {}", e.getMessage());
        }
    }

    // ==================== DATA LOADING ====================

    /**
     * ✅ Load semua dokter dari database ke TableView
     */
    private void loadDoctorData() {
        try {
            logger.info("📂 Loading doctor data from database...");
            
            List<User> doctors = userRepository.findAllDoctors();
            
            if (doctors == null || doctors.isEmpty()) {
                logger.warn("⚠️ No doctors found in database");
                doctorList.clear();
            } else {
                doctorList = FXCollections.observableArrayList(doctors);
                logger.info("✅ Loaded {} doctors from database", doctors.size());
            }
            
            if (tableDoctor != null) {
                tableDoctor.setItems(doctorList);
            }
            
            if (lblDoctorCount != null) {
                lblDoctorCount.setText("Menampilkan " + doctorList.size() + " dokter");
            }
            
        } catch (Exception e) {
            logger.error("❌ Error loading doctor data: {}", e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * ✅ Setup filter options di ComboBox
     */
    private void setupFilterOptions() {
        try {
            if (cbFilterSpecialization != null) {
                cbFilterSpecialization.setItems(SPECIALIZATIONS);
                cbFilterSpecialization.setOnAction(event -> applyFilters());
            }
            
            if (cbFilterStatus != null) {
                ObservableList<String> statuses = FXCollections.observableArrayList(
                    "ACTIVE", "INACTIVE"
                );
                cbFilterStatus.setItems(statuses);
                cbFilterStatus.setOnAction(event -> applyFilters());
            }
            
            logger.info("✅ Filter options setup completed");
        } catch (Exception e) {
            logger.error("❌ Error setting up filter options: {}", e.getMessage());
        }
    }

    /**
     * ✅ Apply filters ke tabel dokter
     * Filter berdasarkan specialization dan status
     */
    private void applyFilters() {
        try {
            logger.info("🔍 Applying filters...");
            
            String selectedSpecialization = cbFilterSpecialization != null ? cbFilterSpecialization.getValue() : null;
            String selectedStatus = cbFilterStatus != null ? cbFilterStatus.getValue() : null;
            
            List<User> filteredDoctors;
            
            // Apply filter kombinasi
            if (selectedSpecialization != null && selectedStatus != null) {
                filteredDoctors = userRepository.findDoctorsBySpecializationAndStatus(selectedSpecialization, selectedStatus);
            } else if (selectedSpecialization != null) {
                filteredDoctors = userRepository.findDoctorsBySpecialization(selectedSpecialization);
            } else if (selectedStatus != null) {
                filteredDoctors = userRepository.findDoctorsByStatus(selectedStatus);
            } else {
                filteredDoctors = userRepository.findAllDoctors();
            }
            
            if (tableDoctor != null) {
                tableDoctor.setItems(FXCollections.observableArrayList(filteredDoctors));
                logger.info("✅ Filtered {} doctors based on criteria", filteredDoctors.size());
            }
            
        } catch (Exception e) {
            logger.error("❌ Error applying filters: {}", e.getMessage());
        }
    }

    // ==================== ADD NEW DOCTOR ====================

    /**
     * ✅ Handler untuk tombol "Tambah Dokter"
     * Membuka modal doctor_form.fxml dalam Stage baru
     */
    @FXML
    private void handleAddNewDoctor() {
        try {
            logger.info("➕ Opening doctor form dialog...");
            
            ClassPathResource resource = new ClassPathResource("fxml/doctor_form.fxml");
            if (!resource.exists()) {
                logger.error("❌ doctor_form.fxml tidak ditemukan!");
                showAlert("Error", "File doctor_form.fxml tidak ditemukan.");
                return;
            }
            
            FXMLLoader loader = new FXMLLoader(resource.getURL());
            loader.setControllerFactory(HealthyApplication.getContext()::getBean);
            Parent root = loader.load();
            
            DoctorFormController formController = loader.getController();
            
            Stage formStage = new Stage();
            formStage.setTitle("Tambah Dokter Baru");
            formStage.setScene(new Scene(root, 550, 700));
            formStage.initModality(Modality.APPLICATION_MODAL);
            
            formStage.setOnHiding(event -> {
                if (formController.isSaved()) {
                    logger.info("✅ Doctor saved successfully, refreshing table...");
                    loadDoctorData();
                    loadDoctorStatistics();
                }
            });
            
            formStage.showAndWait();
            logger.info("✅ Form dialog closed");
            
        } catch (Exception e) {
            logger.error("❌ Error opening doctor form dialog: {}", e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Gagal membuka form dokter.\nError: " + e.getMessage());
        }
    }

    /**
     * ✅ Handler untuk tombol Edit Dokter
     */
    private void handleEditDoctor(User doctor) {
        if (doctor == null) return;
        logger.info("✏️ Editing doctor: {}", doctor.getFullName());
        showAlert("Info", "Fitur edit akan segera hadir!\nDokter: " + doctor.getFullName());
    }

    /**
     * ✅ Handler untuk tombol Delete Dokter
     */
    private void handleDeleteDoctor(User doctor) {
        if (doctor == null) return;
        
        try {
            logger.info("🗑️ Deleting doctor: {}", doctor.getFullName());
            
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Konfirmasi Hapus");
            confirmAlert.setHeaderText("Hapus Dokter?");
            confirmAlert.setContentText("Apakah Anda yakin ingin menghapus dokter '" + doctor.getFullName() + "'?");
            
            if (confirmAlert.showAndWait().filter(response -> response == ButtonType.OK).isPresent()) {
                userRepository.deleteById(doctor.getId());
                logger.info("✅ Doctor deleted successfully");
                loadDoctorData();
                loadDoctorStatistics();
                showAlert("Success", "Dokter berhasil dihapus");
            }
            
        } catch (Exception e) {
            logger.error("❌ Error deleting doctor: {}", e.getMessage());
            showAlert("Error", "Gagal menghapus dokter.\nError: " + e.getMessage());
        }
    }

    // ==================== HELPER METHODS ====================

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
