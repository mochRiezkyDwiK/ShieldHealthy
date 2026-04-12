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

/**
 * Controller untuk Admin Dashboard
 * Mengelola interface admin dengan berbagai fitur administratif
 * menggunakan Dynamic Content Loading di contentArea
 * ✅ Database synchronized dengan Constructor Injection
 */
@Component
public class AdminDashboardController {

    private static final Logger logger = LoggerFactory.getLogger(AdminDashboardController.class);

    // ✅ Constructor Injection untuk Database Access
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;

    // FXML Components
    @FXML private Label lblAdminName;
    @FXML private Label lblAdminRole;
    @FXML private Label lblWelcomeMessage;
    @FXML private Label lblTime;
    @FXML private Label lblTotalUser;
    @FXML private Label lblTotalAppointment;
    @FXML private Label lblPendingAppt;
    @FXML private Label lblRevenue;
    @FXML private VBox contentArea;  // ✅ Kontainer untuk dynamic content loading

    // ✅ Constructor dengan Dependency Injection
    public AdminDashboardController(UserRepository userRepository, 
                                   AppointmentRepository appointmentRepository) {
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @FXML
    public void initialize() {
        logger.info("🚀 Initializing Admin Dashboard Controller");
        try {
            // Delay semua operasi untuk memastikan @FXML injection selesai
            Platform.runLater(() -> {
                logger.info("📂 Loading admin data dan initializing UI");
                
                try {
                    // ✅ Cek apakah labels sudah ter-inject
                    if (lblAdminName == null || lblAdminRole == null || lblWelcomeMessage == null) {
                        logger.error("❌ Some @FXML labels are NULL! Check fx:id in FXML:");
                        logger.error("lblAdminName={}, lblAdminRole={}, lblWelcomeMessage={}",
                            lblAdminName, lblAdminRole, lblWelcomeMessage);
                        return;
                    }
                    
                    // Load admin data dari session
                    loadAdminData();
                    
                    // ✅ NEW: Load statistik dari database
                    loadStatistics();
                    
                    // ✅ NEW: Start clock untuk update waktu setiap detik
                    startClock();
                    
                    // Load initial dashboard view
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

    /**
     * ✅ Load data admin dari UserSession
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
     * Query ke database untuk dapatkan:
     * - Total User
     * - Total Appointment
     * - Pending Appointments
     * - Total Revenue dari PAID appointments
     */
    private void loadStatistics() {
        try {
            logger.info("📊 Loading statistics from database...");
            
            // ✅ Query 1: Total Users
            long totalUsers = userRepository.count();
            if (lblTotalUser != null) {
                lblTotalUser.setText(String.valueOf(totalUsers));
            }
            logger.info("✅ Total Users: {}", totalUsers);
            
            // ✅ Query 2: Total Appointments
            long totalAppointments = appointmentRepository.count();
            if (lblTotalAppointment != null) {
                lblTotalAppointment.setText(String.valueOf(totalAppointments));
            }
            logger.info("✅ Total Appointments: {}", totalAppointments);
            
            // ✅ Query 3: Count PENDING Appointments
            long pendingAppointments = appointmentRepository.countByStatus(AppointmentStatus.PENDING);
            if (lblPendingAppt != null) {
                lblPendingAppt.setText(String.valueOf(pendingAppointments));
            }
            logger.info("✅ Pending Appointments: {}", pendingAppointments);
            
            // ✅ Query 4: Total Revenue dari PAID appointments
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
     * ✅ NEW METHOD: Start Clock untuk update lblTime setiap detik
     * Menggunakan Timeline untuk refresh waktu real-time
     */
    private void startClock() {
        if (lblTime == null) {
            logger.warn("⚠️ lblTime tidak ditemukan di FXML");
            return;
        }
        
        // ✅ Timeline yang berjalan setiap 1 detik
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

    /**
     * ✅ METHOD UTAMA: Load FXML view ke contentArea
     * Membersihkan konten lama dan memuat FXML baru dengan Spring Context
     * @param fxmlPath Path ke file FXML (contoh: admin_home_content.fxml)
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

    /**
     * ✅ Menu: Dashboard Utama (Home)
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

    /**
     * ✅ Logout - Kembali ke Login Screen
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

