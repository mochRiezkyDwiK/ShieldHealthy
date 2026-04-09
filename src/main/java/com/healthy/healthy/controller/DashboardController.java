package com.healthy.healthy.controller;

import com.healthy.healthy.HealthyApplication;
import com.healthy.healthy.model.UserSession;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * DashboardController mengelola navigasi dinamis antar view menggunakan StackPane
 * dan mengintegrasikan Spring ApplicationContext untuk injectkan dependencies ke setiap controller
 */
@Component
public class DashboardController {

    @FXML private Label lblUserName;
    @FXML private Label lblUserRole;
    @FXML private StackPane contentPane; // Kontainer untuk view dinamis
    @FXML private VBox sidebar; // Sidebar untuk highlight menu aktif

    // Referensi ke buttons untuk menandai menu aktif
    private Button activeMenuButton = null;

    @FXML
    public void initialize() {
        if (UserSession.getUser() != null) {
            lblUserName.setText(UserSession.getUser().getFullName());
            lblUserRole.setText("Pasien");
        }
        
        // Load dashboard sebagai view default
        showDashboard();
    }

    /**
     * Method untuk load view secara dinamis dari file FXML
     * 
     * @param fxmlFile nama file FXML (contoh: "profile_view.fxml")
     * 
     * Cara Kerja:
     * 1. Clear StackPane terlebih dahulu
     * 2. Buat FXMLLoader dengan path ke file FXML
     * 3. Set ControllerFactory menggunakan Spring ApplicationContext
     *    -> Ini memastikan semua @Autowired di controller ter-inject dengan benar
     * 4. Load FXML sebagai Parent node
     * 5. Tambahkan ke contentPane
     */
    public void loadView(String fxmlFile) {
        try {
            // Langkah 1: Hapus semua children dari contentPane
            contentPane.getChildren().clear();
            
            // Langkah 2: Buat FXMLLoader dengan resource dari classpath
            FXMLLoader loader = new FXMLLoader(
                new ClassPathResource("fxml/" + fxmlFile).getURL()
            );
            
            // Langkah 3: Set ControllerFactory dari Spring ApplicationContext
            // Ini penting!!! Tanpa ini, @Autowired tidak akan bekerja
            ApplicationContext context = HealthyApplication.getContext();
            if (context != null) {
                loader.setControllerFactory(context::getBean);
            } else {
                showError("Error", "Spring ApplicationContext belum diinisialisasi!");
                return;
            }
            
            // Langkah 4: Load FXML file
            Parent view = loader.load();
            
            // Langkah 5: Tambahkan view ke container
            contentPane.getChildren().add(view);
            
            System.out.println("✓ View berhasil dimuat: " + fxmlFile);
            
        } catch (java.net.MalformedURLException e) {
            System.err.println("✗ File FXML tidak ditemukan: " + fxmlFile);
            showError("File Tidak Ditemukan", 
                "File FXML '" + fxmlFile + "' tidak ditemukan di folder resources/fxml/");
        } catch (Exception e) {
            System.err.println("✗ Gagal memuat view: " + fxmlFile);
            e.printStackTrace();
            showError("Error", 
                "Terjadi kesalahan saat memuat view: " + e.getMessage());
        }
    }

    /**
     * Highlight menu item yang sedang aktif
     */
    private void setActiveMenu(Button button) {
        // Remove active state dari button sebelumnya
        if (activeMenuButton != null) {
            activeMenuButton.getStyleClass().remove("menu-active");
        }
        
        // Set active state ke button saat ini
        activeMenuButton = button;
        if (button != null) {
            button.getStyleClass().add("menu-active");
        }
    }

    /**
     * Menampilkan dialog error ke user
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // ============= EVENT HANDLERS UNTUK SIDEBAR BUTTONS =============
    
    /**
     * Handler untuk tombol "Dashboard"
     * Tampilkan dashboard overview page
     */
    @FXML 
    public void showDashboard() {
        loadView("dashboard_main.fxml");
        // Highlight menu button
        if (sidebar != null) {
            // Find dashboard button dan highlight
            for (var node : sidebar.getChildren()) {
                if (node instanceof Button) {
                    Button btn = (Button) node;
                    if (btn.getText().contains("Dashboard")) {
                        setActiveMenu(btn);
                        break;
                    }
                }
            }
        }
    }
    
    /**
     * Handler untuk tombol "Profil Saya"
     * Load profile view dari file profile_view.fxml
     * 
     * Ketika user klik tombol di sidebar:
     * <Button text="👤 Profil Saya" onAction="#showProfile" ... />
     * -> Method ini otomatis dipanggil
     */
    @FXML 
    public void showProfile() {
        loadView("profile_view.fxml");
        // Highlight menu button
        if (sidebar != null) {
            for (var node : sidebar.getChildren()) {
                if (node instanceof Button) {
                    Button btn = (Button) node;
                    if (btn.getText().contains("Profil")) {
                        setActiveMenu(btn);
                        break;
                    }
                }
            }
        }
    }
    
    /**
     * Handler untuk tombol "Booking Dokter"
     * Load booking view dari file booking_view.fxml
     */
    @FXML 
    public void showBooking() {
        loadView("booking_view.fxml");
        // Highlight menu button
        if (sidebar != null) {
            for (var node : sidebar.getChildren()) {
                if (node instanceof Button) {
                    Button btn = (Button) node;
                    if (btn.getText().contains("Booking")) {
                        setActiveMenu(btn);
                        break;
                    }
                }
            }
        }
    }
    
    /**
     * Handler untuk tombol "Diagnosa"
     * Load diagnosis view dari file diagnosis_view.fxml
     */
    @FXML 
    public void showDiagnosis() {
        loadView("diagnosis_view.fxml");
        // Highlight menu button
        if (sidebar != null) {
            for (var node : sidebar.getChildren()) {
                if (node instanceof Button) {
                    Button btn = (Button) node;
                    if (btn.getText().contains("Diagnosa")) {
                        setActiveMenu(btn);
                        break;
                    }
                }
            }
        }
    }
    
    /**
     * Handler untuk tombol "Pembayaran"
     * Load payment view dari file payment_view.fxml
     */
    @FXML 
    public void showPayment() {
        loadView("payment_view.fxml");
        // Highlight menu button
        if (sidebar != null) {
            for (var node : sidebar.getChildren()) {
                if (node instanceof Button) {
                    Button btn = (Button) node;
                    if (btn.getText().contains("Pembayaran")) {
                        setActiveMenu(btn);
                        break;
                    }
                }
            }
        }
    }
    
    /**
     * Handler untuk tombol "Pengaturan"
     * Load settings view dari file settings_view.fxml
     */
    @FXML 
    public void showSettings() {
        loadView("settings_view.fxml");
        // Highlight menu button
        if (sidebar != null) {
            for (var node : sidebar.getChildren()) {
                if (node instanceof Button) {
                    Button btn = (Button) node;
                    if (btn.getText().contains("Pengaturan")) {
                        setActiveMenu(btn);
                        break;
                    }
                }
            }
        }
    }
    
    /**
     * Handler untuk tombol "Bantuan"
     * Load help view dari file help_view.fxml
     */
    @FXML 
    public void showHelp() {
        loadView("help_view.fxml");
        // Highlight menu button
        if (sidebar != null) {
            for (var node : sidebar.getChildren()) {
                if (node instanceof Button) {
                    Button btn = (Button) node;
                    if (btn.getText().contains("Bantuan")) {
                        setActiveMenu(btn);
                        break;
                    }
                }
            }
        }
    }
    
    /**
     * Handler untuk tombol "Logout"
     * Clear user session dan close aplikasi
     */
    @FXML
    public void handleLogout() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Konfirmasi Logout");
        confirmAlert.setHeaderText("Anda yakin ingin logout?");
        confirmAlert.setContentText("Sesi Anda akan berakhir dan aplikasi akan ditutup.");
        
        var result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            UserSession.cleanUser();
            System.exit(0);
        }
    }
}