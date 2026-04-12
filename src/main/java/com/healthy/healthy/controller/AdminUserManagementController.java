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
 * Controller untuk Manajemen User di Admin Panel
 * 
 * Features:
 * - Load user data dari database dengan TableView
 * - CellValueFactory untuk auto-binding kolom
 * - Tambah user baru dengan dialog form
 * - Validasi input: username & password
 * - Refresh tabel setelah save
 * 
 * Author: Shield Health Development Team
 * Date: April 12, 2026
 */
@Component
public class AdminUserManagementController {

    private static final Logger logger = LoggerFactory.getLogger(AdminUserManagementController.class);

    // ==================== DEPENDENCY INJECTION ====================
    private final UserRepository userRepository;

    // ==================== FXML COMPONENTS ====================
    @FXML private TextField tfSearchUser;
    @FXML private ComboBox<String> cbFilterRole;
    @FXML private ComboBox<String> cbFilterStatus;
    @FXML private TableView<User> tableUser;
    @FXML private TableColumn<User, Long> colId;
    @FXML private TableColumn<User, String> colNama;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colEmail;
    @FXML private TableColumn<User, String> colRole;
    @FXML private TableColumn<User, String> colStatus;
    @FXML private TableColumn<User, Void> colAksi;
    @FXML private Button btnAddNewUser;
    @FXML private Label lblUserCount;
    @FXML private Pagination pagination;

    private ObservableList<User> userList = FXCollections.observableArrayList();

    // ==================== CONSTRUCTOR ====================
    /**
     * Constructor dengan Dependency Injection
     */
    public AdminUserManagementController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ==================== INITIALIZATION ====================
    /**
     * ✅ Initialize dipanggil otomatis saat FXML di-load
     * 
     * Setup:
     * 1. ConfigureCellValueFactory untuk auto-binding kolom
     * 2. Setup tombol "Tambah User Baru"
     * 3. Load data dari database
     */
    @FXML
    public void initialize() {
        logger.info("🚀 Initializing Admin User Management Controller");
        
        Platform.runLater(() -> {
            try {
                // ✅ STEP 1: Setup CellValueFactory untuk binding kolom
                setupTableColumns();
                
                // ✅ STEP 2: Setup button "Tambah User Baru"
                if (btnAddNewUser != null) {
                    btnAddNewUser.setOnAction(event -> handleAddNewUser());
                    logger.info("✅ Tombol 'Tambah User Baru' berhasil di-setup");
                }
                
                // ✅ STEP 3: Load data user dari database
                loadUserData();
                
                // ✅ STEP 4: Setup filter combo boxes
                setupFilterOptions();
                
                logger.info("✅ Admin User Management Controller initialized successfully");
                
            } catch (Exception e) {
                logger.error("❌ Error during initialization: {}", e.getMessage());
                e.printStackTrace();
            }
        });
    }

    // ==================== SETUP METHODS ====================

    /**
     * ✅ Setup CellValueFactory untuk binding kolom ke User fields
     * Memastikan setiap kolom terhubung dengan property User
     */
    private void setupTableColumns() {
        try {
            logger.info("📊 Setting up TableColumn CellValueFactory...");
            
            // ✅ Kolom ID
            if (colId != null) {
                colId.setCellValueFactory(new PropertyValueFactory<>("id"));
            }
            
            // ✅ Kolom Nama (fullName)
            if (colNama != null) {
                colNama.setCellValueFactory(new PropertyValueFactory<>("fullName"));
            }
            
            // ✅ Kolom Username
            if (colUsername != null) {
                colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
            }
            
            // ✅ Kolom Email (dari phoneNumber field untuk sekarang, bisa ditambah email field)
            if (colEmail != null) {
                colEmail.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
            }
            
            // ✅ Kolom Role
            if (colRole != null) {
                colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
                // Add badge style untuk role
                colRole.setCellFactory(column -> new TableCell<User, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                            setStyle("");
                        } else {
                            setText(item);
                            // Style badge berdasarkan role
                            if ("ADMIN".equals(item)) {
                                setStyle("-fx-text-fill: #EF4444; -fx-font-weight: bold;");
                            } else if ("DOCTOR".equals(item)) {
                                setStyle("-fx-text-fill: #3B82F6; -fx-font-weight: bold;");
                            } else {
                                setStyle("-fx-text-fill: #10B981; -fx-font-weight: bold;");
                            }
                        }
                    }
                });
            }
            
            // ✅ Kolom Status (placeholder)
            if (colStatus != null) {
                colStatus.setCellValueFactory(new PropertyValueFactory<>("role"));
                colStatus.setCellFactory(column -> new TableCell<User, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setText(null);
                        } else {
                            setText("Active");
                            setStyle("-fx-text-fill: #10B981;");
                        }
                    }
                });
            }
            
            // ✅ Kolom Aksi (Edit & Delete buttons)
            if (colAksi != null) {
                colAksi.setCellFactory(param -> new TableCell<User, Void>() {
                    private final Button btnEdit = new Button("✏️ Edit");
                    private final Button btnDelete = new Button("🗑️ Delete");
                    
                    {
                        btnEdit.setStyle("-fx-font-size: 10; -fx-padding: 5 10;");
                        btnDelete.setStyle("-fx-font-size: 10; -fx-padding: 5 10; -fx-text-fill: #EF4444;");
                        
                        btnEdit.setOnAction(event -> {
                            User user = getTableView().getItems().get(getIndex());
                            handleEditUser(user);
                        });
                        
                        btnDelete.setOnAction(event -> {
                            User user = getTableView().getItems().get(getIndex());
                            handleDeleteUser(user);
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
            e.printStackTrace();
        }
    }

    /**
     * ✅ Setup filter options di ComboBox
     */
    private void setupFilterOptions() {
        try {
            if (cbFilterRole != null) {
                ObservableList<String> roles = FXCollections.observableArrayList(
                    "ADMIN", "DOCTOR", "PATIENT"
                );
                cbFilterRole.setItems(roles);
            }
            
            if (cbFilterStatus != null) {
                ObservableList<String> statuses = FXCollections.observableArrayList(
                    "Active", "Inactive"
                );
                cbFilterStatus.setItems(statuses);
            }
            
            logger.info("✅ Filter options setup completed");
        } catch (Exception e) {
            logger.error("❌ Error setting up filter options: {}", e.getMessage());
        }
    }

    // ==================== DATA LOADING ====================

    /**
     * ✅ Load semua user dari database ke TableView
     * Dipanggil saat initialize dan setelah save user baru
     */
    private void loadUserData() {
        try {
            logger.info("📂 Loading user data from database...");
            
            // ✅ Query semua user dari database
            List<User> users = userRepository.findAll();
            
            if (users == null || users.isEmpty()) {
                logger.warn("⚠️ No users found in database");
                userList.clear();
            } else {
                userList = FXCollections.observableArrayList(users);
                logger.info("✅ Loaded {} users from database", users.size());
            }
            
            // ✅ Set items ke tableView
            if (tableUser != null) {
                tableUser.setItems(userList);
            }
            
            // ✅ Update label jumlah user
            if (lblUserCount != null) {
                lblUserCount.setText("Menampilkan 1-" + userList.size() + " dari " + userList.size() + " user");
            }
            
        } catch (Exception e) {
            logger.error("❌ Error loading user data: {}", e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================== ADD NEW USER ====================

    /**
     * ✅ Handler untuk tombol "Tambah User Baru"
     * Membuka dialog form user_form.fxml dalam Stage baru (Modal)
     */
    @FXML
    private void handleAddNewUser() {
        try {
            logger.info("➕ Opening user form dialog...");
            
            // ✅ Load user_form.fxml
            ClassPathResource resource = new ClassPathResource("fxml/user_form.fxml");
            if (!resource.exists()) {
                logger.error("❌ user_form.fxml tidak ditemukan!");
                showAlert("Error", "File user_form.fxml tidak ditemukan.");
                return;
            }
            
            FXMLLoader loader = new FXMLLoader(resource.getURL());
            loader.setControllerFactory(HealthyApplication.getContext()::getBean);
            Parent root = loader.load();
            
            // ✅ Dapatkan controller dari FXML
            UserFormController formController = loader.getController();
            
            // ✅ Buat Stage baru (Modal Dialog)
            Stage formStage = new Stage();
            formStage.setTitle("Tambah User Baru");
            formStage.setScene(new Scene(root, 500, 600));
            formStage.initModality(Modality.APPLICATION_MODAL);  // Block parent window
            
            // ✅ Set callback ketika form ditutup
            formStage.setOnHiding(event -> {
                if (formController.isSaved()) {
                    logger.info("✅ User saved successfully, refreshing table...");
                    loadUserData();
                }
            });
            
            // ✅ Show modal dialog
            formStage.showAndWait();
            
            logger.info("✅ Form dialog closed");
            
        } catch (Exception e) {
            logger.error("❌ Error opening user form dialog: {}", e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Gagal membuka form user.\nError: " + e.getMessage());
        }
    }

    /**
     * ✅ Handler untuk tombol Edit User
     * @param user User yang akan di-edit
     */
    private void handleEditUser(User user) {
        if (user == null) {
            showAlert("Error", "Pilih user untuk di-edit");
            return;
        }
        
        try {
            logger.info("✏️ Editing user: {}", user.getUsername());
            
            // TODO: Implementasi edit user form
            showAlert("Info", "Fitur edit akan segera hadir!\nUser: " + user.getUsername());
            
        } catch (Exception e) {
            logger.error("❌ Error editing user: {}", e.getMessage());
        }
    }

    /**
     * ✅ Handler untuk tombol Delete User
     * @param user User yang akan dihapus
     */
    private void handleDeleteUser(User user) {
        if (user == null) {
            showAlert("Error", "Pilih user untuk dihapus");
            return;
        }
        
        try {
            logger.info("🗑️ Deleting user: {}", user.getUsername());
            
            // ✅ Confirmation dialog
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Konfirmasi Hapus");
            confirmAlert.setHeaderText("Hapus User?");
            confirmAlert.setContentText("Apakah Anda yakin ingin menghapus user '" + user.getFullName() + "'?");
            
            if (confirmAlert.showAndWait().filter(response -> response == ButtonType.OK).isPresent()) {
                userRepository.deleteById(user.getId());
                logger.info("✅ User deleted successfully");
                loadUserData();
                showAlert("Success", "User berhasil dihapus");
            }
            
        } catch (Exception e) {
            logger.error("❌ Error deleting user: {}", e.getMessage());
            showAlert("Error", "Gagal menghapus user.\nError: " + e.getMessage());
        }
    }

    // ==================== HELPER METHODS ====================

    /**
     * ✅ Helper: Show Alert Dialog
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
