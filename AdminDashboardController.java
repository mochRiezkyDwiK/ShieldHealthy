/**
 * ✅ COMPLETE AdminDashboardController.java dengan Database Synchronization
 * 
 * Features:
 * - Constructor Injection untuk UserRepository & AppointmentRepository
 * - Real-time Statistics Loading dari MySQL Database
 * - Clock Timeline untuk Update Waktu Setiap Detik
 * - Dynamic Content Loading dengan loadView()
 * - Complete Navigation System untuk Admin Dashboard
 * 
 * Author: Shield Health Development Team
 * Date: April 12, 2026
 * Framework: Spring Boot 3.5.13 + JavaFX 21
 */

package com.healthy.healthy.controller;

import com.healthy.healthy.HealthyApplication;
import com.healthy.healthy.model.Appointment;
import com.healthy.healthy.model.AppointmentStatus;
import com.healthy.healthy.model.PaymentStatus;
import com.healthy.healthy.model.User;
import com.healthy.healthy.model.UserSession;
import com.healthy.healthy.repository.AppointmentRepository;
import com.healthy.healthy.repository.UserRepository;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class AdminDashboardController {

    private static final Logger logger = LoggerFactory.getLogger(AdminDashboardController.class);

    // ==================== DEPENDENCY INJECTION ====================
    // ✅ Constructor Injection untuk Database Access
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;

    // ==================== FXML COMPONENTS ====================
    @FXML private Label lblAdminName;
    @FXML private Label lblAdminRole;
    @FXML private Label lblWelcomeMessage;
    @FXML private Label lblTime;                    // ✅ Real-time Clock
    @FXML private Label lblTotalUser;               // ✅ DB: count()
    @FXML private Label lblTotalAppointment;        // ✅ DB: count()
    @FXML private Label lblPendingAppt;             // ✅ DB: countByStatus(PENDING)
    @FXML private Label lblRevenue;                 // ✅ DB: getTotalRevenueFromPaidAppointments()
    @FXML private VBox contentArea;                 // ✅ Dynamic Content Container

    // ==================== CONSTRUCTOR ====================
    /**
     * ✅ Constructor dengan Dependency Injection
     * Spring akan auto-inject UserRepository dan AppointmentRepository
     */
    public AdminDashboardController(UserRepository userRepository, 
                                   AppointmentRepository appointmentRepository) {
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
    }

    // ==================== INITIALIZATION ====================
    /**
     * ✅ MAIN INITIALIZATION METHOD
     * Dipanggil otomatis oleh FXMLLoader setelah FXML di-load
     * 
     * Sequence:
     * 1. Platform.runLater() - Ensure thread safety untuk FX updates
     * 2. loadAdminData() - Get user dari session
     * 3. loadStatistics() - Query database untuk 4 statistik
     * 4. startClock() - Start timeline untuk real-time clock
     * 5. showDashboard() - Load default admin_home_content.fxml
     */
    @FXML
    public void initialize() {
        logger.info("🚀 Initializing Admin Dashboard Controller");
        try {
            Platform.runLater(() -> {
                logger.info("📂 Loading admin data dan initializing UI");
                
                try {
                    // Null check untuk FXML injection
                    if (lblAdminName == null || lblAdminRole == null || lblWelcomeMessage == null) {
                        logger.error("❌ Some @FXML labels are NULL! Check fx:id in FXML");
                        return;
                    }
                    
                    // ✅ STEP 1: Load session user data
                    loadAdminData();
                    
                    // ✅ STEP 2: Load database statistics (REAL-TIME)
                    loadStatistics();
                    
                    // ✅ STEP 3: Start real-time clock
                    startClock();
                    
                    // ✅ STEP 4: Load default dashboard view
                    showDashboard();
                    
                } catch (Exception e) {
                    logger.error("❌ Error saat setup admin data: {}", e.getMessage());
                    e.printStackTrace();
                }
            });
        } catch (Exception e) {
            logger.error("❌ Error saat initialize: {}", e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================== DATA LOADING METHODS ====================

    /**
     * ✅ Load admin data dari UserSession
     * Data ini dari login sebelumnya, bukan dari database
     */
    private void loadAdminData() {
        User admin = UserSession.getUser();
        if (admin != null) {
            if (lblAdminName != null) {
                lblAdminName.setText(admin.getFullName());
            }
            if (lblAdminRole != null) {
                lblAdminRole.setText(admin.getRole());
            }
            if (lblWelcomeMessage != null) {
                lblWelcomeMessage.setText("Selamat datang kembali, " + admin.getFullName() + "!");
            }
            logger.info("✅ Admin Dashboard loaded untuk: {}", admin.getFullName());
        } else {
            logger.error("❌ User session tidak ditemukan!");
            showAlert("Error", "Session User tidak ditemukan. Silakan login ulang.");
        }
    }

    /**
     * ✅ NEW METHOD: Load Statistik dari Database secara Real-time
     * 
     * Query yang dijalankan:
     * 1. SELECT COUNT(*) FROM users
     * 2. SELECT COUNT(*) FROM appointments
     * 3. SELECT COUNT(*) FROM appointments WHERE status = 'PENDING'
     * 4. SELECT SUM(biaya) FROM appointments WHERE payment_status = 'PAID'
     */
    private void loadStatistics() {
        try {
            logger.info("📊 Loading statistics from database...");
            
            // ==================== Query 1: Total Users ====================
            long totalUsers = userRepository.count();
            if (lblTotalUser != null) {
                lblTotalUser.setText(String.valueOf(totalUsers));
            }
            logger.info("✅ Total Users: {}", totalUsers);
            
            // ==================== Query 2: Total Appointments ====================
            long totalAppointments = appointmentRepository.count();
            if (lblTotalAppointment != null) {
                lblTotalAppointment.setText(String.valueOf(totalAppointments));
            }
            logger.info("✅ Total Appointments: {}", totalAppointments);
            
            // ==================== Query 3: Pending Appointments ====================
            long pendingAppointments = appointmentRepository.countByStatus(AppointmentStatus.PENDING);
            if (lblPendingAppt != null) {
                lblPendingAppt.setText(String.valueOf(pendingAppointments));
            }
            logger.info("✅ Pending Appointments: {}", pendingAppointments);
            
            // ==================== Query 4: Total Revenue (PAID only) ====================
            Double totalRevenue = appointmentRepository.getTotalRevenueFromPaidAppointments();
            if (lblRevenue != null) {
                if (totalRevenue != null && totalRevenue > 0) {
                    // Format sebagai Rupiah (Rp)
                    String formattedRevenue = "Rp " + String.format("%,.0f", totalRevenue);
                    lblRevenue.setText(formattedRevenue);
                } else {
                    lblRevenue.setText("Rp 0");
                }
            }
            logger.info("✅ Total Revenue: Rp {}", totalRevenue != null ? totalRevenue : 0);
            
        } catch (Exception e) {
            logger.error("❌ Error loading statistics: {}", e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * ✅ NEW METHOD: Start Clock untuk update lblTime setiap 1 detik
     * Menggunakan Timeline (JavaFX animation API)
     * 
     * Timer yang terus berjalan dengan format: HH:mm:ss | dd/MM/yyyy
     */
    private void startClock() {
        if (lblTime == null) {
            logger.warn("⚠️ lblTime tidak ditemukan di FXML");
            return;
        }
        
        // ✅ Timeline yang berjalan setiap 1000ms (1 detik)
        Timeline timeline = new Timeline(
            new KeyFrame(Duration.millis(1000), event -> {
                LocalDateTime now = LocalDateTime.now();
                String timeString = now.format(DateTimeFormatter.ofPattern("HH:mm:ss | dd/MM/yyyy"));
                lblTime.setText(timeString);
            })
        );
        
        // ✅ Set cycle count tak terbatas (terus berjalan)
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
        
        logger.info("✅ Clock started, updating lblTime every second");
    }

    // ==================== DYNAMIC CONTENT LOADING ====================

    /**
     * ✅ MAIN METHOD: Load FXML view ke contentArea
     * Mengganti konten lama dengan FXML baru
     * Spring Context dipelihara agar @Autowired tetap aktif
     * 
     * @param fxmlPath Path relatif ke file FXML (contoh: "admin_home_content.fxml")
     */
    private void loadView(String fxmlPath) {
        try {
            logger.info("📂 Loading view: {}", fxmlPath);

            // ✅ Bersihkan children yang lama dari contentArea
            contentArea.getChildren().clear();

            // ✅ Cek apakah file FXML ada
            ClassPathResource resource = new ClassPathResource("fxml/" + fxmlPath);
            if (!resource.exists()) {
                logger.error("❌ File FXML tidak ditemukan: fxml/{}", fxmlPath);
                showAlert("File Not Found", "File FXML '" + fxmlPath + "' tidak ditemukan.");
                return;
            }

            // ✅ Load FXML dengan Spring Context agar @Autowired tetap aktif
            FXMLLoader loader = new FXMLLoader(resource.getURL());
            loader.setControllerFactory(HealthyApplication.getContext()::getBean);
            Parent root = loader.load();

            // ✅ Atur agar konten memenuhi seluruh ruang contentArea
            VBox.setVgrow(root, Priority.ALWAYS);
            root.styleProperty().set("-fx-padding: 0;");

            // ✅ Tambahkan root ke contentArea
            contentArea.getChildren().add(root);

            logger.info("✅ View berhasil dimuat: {}", fxmlPath);

        } catch (java.io.IOException e) {
            logger.error("❌ Error loading FXML '{}': {}", fxmlPath, e.getMessage());
            showAlert("Loading Error", "Gagal memuat view.\nError: " + e.getMessage());
        } catch (Exception e) {
            logger.error("❌ Unexpected error saat load view '{}': {}", fxmlPath, e.getMessage());
            showAlert("Error", "Terjadi kesalahan tidak terduga.\nError: " + e.getMessage());
        }
    }

    // ==================== SIDEBAR MENU HANDLERS ====================

    /**
     * ✅ Menu: Dashboard Utama (Home) - Statistics Overview
     */
    @FXML
    public void showDashboard() {
        logger.info("📊 Navigasi ke: Dashboard Utama");
        loadView("admin_home_content.fxml");
    }

    /**
     * ✅ Menu: Manajemen User
     */
    @FXML
    public void showUserManagement() {
        logger.info("👥 Navigasi ke: Manajemen User");
        loadView("admin_user_management.fxml");
    }

    /**
     * ✅ Menu: Manajemen Dokter
     */
    @FXML
    public void showDoctorManagement() {
        logger.info("🏥 Navigasi ke: Manajemen Dokter");
        loadView("admin_doctor_management.fxml");
    }

    /**
     * ✅ Menu: Manajemen Booking
     */
    @FXML
    public void showBookingManagement() {
        logger.info("📅 Navigasi ke: Manajemen Booking");
        loadView("admin_booking_management.fxml");
    }

    /**
     * ✅ Menu: Manajemen Pembayaran
     */
    @FXML
    public void showPaymentManagement() {
        logger.info("💳 Navigasi ke: Manajemen Pembayaran");
        loadView("admin_payment_management.fxml");
    }

    /**
     * ✅ Menu: Laporan & Analytics
     */
    @FXML
    public void showReports() {
        logger.info("📋 Navigasi ke: Laporan & Analytics");
        loadView("admin_reports.fxml");
    }

    /**
     * ✅ Menu: Pengaturan Sistem
     */
    @FXML
    public void showSettings() {
        logger.info("⚙️ Navigasi ke: Pengaturan Sistem");
        loadView("admin_settings.fxml");
    }

    /**
     * ✅ Menu: Logs & Audit
     */
    @FXML
    public void showLogs() {
        logger.info("📜 Navigasi ke: Logs & Audit");
        loadView("admin_logs.fxml");
    }

    // ==================== LOGOUT ====================

    /**
     * ✅ Logout - Clear session dan kembali ke Login Screen
     */
    @FXML
    public void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Konfirmasi Logout");
        alert.setHeaderText(null);
        alert.setContentText("Apakah Anda yakin ingin logout?");
        
        if (alert.showAndWait().filter(response -> response.getButtonData().isDefaultButton()).isPresent()) {
            try {
                // ✅ Clear user session
                User loggedOutUser = UserSession.getUser();
                UserSession.cleanUser();
                logger.info("✅ User berhasil logout: {}", loggedOutUser != null ? loggedOutUser.getFullName() : "Unknown");
                
                // ✅ Navigasi kembali ke login.fxml
                navigateToLogin();
            } catch (Exception e) {
                logger.error("❌ Error saat logout: {}", e.getMessage());
                showAlert("Logout Error", "Gagal saat logout.\nError: " + e.getMessage());
            }
        }
    }

    /**
     * ✅ Navigasi ke Login Screen dengan mengganti Scene
     */
    private void navigateToLogin() {
        try {
            logger.info("📋 Navigasi ke Login Screen");

            // ✅ Dapatkan Stage dari contentArea
            Stage stage = (Stage) contentArea.getScene().getWindow();

            // ✅ Load login.fxml
            ClassPathResource resource = new ClassPathResource("fxml/login.fxml");
            FXMLLoader loader = new FXMLLoader(resource.getURL());
            loader.setControllerFactory(HealthyApplication.getContext()::getBean);
            Parent loginRoot = loader.load();

            // ✅ Buat Scene baru dan set ke Stage
            Scene loginScene = new Scene(loginRoot, 800, 600);
            loginScene.getStylesheets().add("css/modern_style.css");

            stage.setScene(loginScene);
            stage.setTitle("Shield Health - Login");
            stage.setWidth(800);
            stage.setHeight(600);
            stage.centerOnScreen();

            logger.info("✅ Berhasil navigasi ke Login Screen");

        } catch (java.io.IOException e) {
            logger.error("❌ Error loading login.fxml: {}", e.getMessage());
            showAlert("Navigation Error", "Gagal memuat login screen.\nError: " + e.getMessage());
        } catch (Exception e) {
            logger.error("❌ Unexpected error saat navigasi ke login: {}", e.getMessage());
            showAlert("Error", "Terjadi kesalahan tidak terduga.\nError: " + e.getMessage());
        }
    }

    // ==================== HELPER METHODS ====================

    /**
     * ✅ Helper: Tampilkan Alert Dialog
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        logger.warn("⚠️ [{}] {}", title, message);
    }
}
