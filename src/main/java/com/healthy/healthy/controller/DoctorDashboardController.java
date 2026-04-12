package com.healthy.healthy.controller;

import com.healthy.healthy.HealthyApplication;
import com.healthy.healthy.model.*;
import com.healthy.healthy.repository.AppointmentRepository;
import com.healthy.healthy.repository.UserRepository;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DoctorDashboardController {

    private static final Logger logger = LoggerFactory.getLogger(DoctorDashboardController.class);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private UserRepository userRepository;

    // ============= FXML Components =============
    @FXML private Label lblWelcome, lblDate, lblTime, lblDoctorName, lblDoctorRole;
    @FXML private Label lblAntreAntrean, lblPasienSelesai, lblTotalKonsultasi;
    @FXML private TextField txtSearch;
    @FXML private Button btnClearSearch;
    @FXML private TableView<Appointment> tblPasien;
    @FXML private TableColumn<Appointment, Integer> colNo;
    @FXML private TableColumn<Appointment, String> colPasien, colJam, colKeluhan, colStatus;
    @FXML private TableColumn<Appointment, Void> colAksi;
    @FXML private VBox panelNoSelection, panelPatientInfo;
    @FXML private Label lblPanelNama, lblPanelUsia, lblPanelGoldar;
    @FXML private TextArea txtAreaAlergi, txtAreaCatatanMedis;

    // ============= State Management =============
    private final ObservableList<Appointment> allAppointmentList = FXCollections.observableArrayList();
    private final ObservableList<Appointment> filteredAppointmentList = FXCollections.observableArrayList();
    private String doctorName;
    private Timeline timelineForClock;

    // ============= No-arg Constructor (Dependencies injected via @Autowired) =============
    public DoctorDashboardController() {
        // Dependencies injected by Spring via @Autowired
    }

    @FXML
    public void initialize() {
        Platform.runLater(() -> {
            try {
                User currentDoctor = UserSession.getUser();
                if (currentDoctor == null) {
                    forceLogout();
                    return;
                }
                doctorName = currentDoctor.getFullName();
                logger.info("✅ Doctor Logged In: {}", doctorName);

                if (lblWelcome != null) {
                    lblWelcome.setText("👨‍⚕️ Selamat Datang Kembali, Dr. " + doctorName);
                }
                if (lblDoctorName != null) {
                    lblDoctorName.setText("Dr. " + doctorName);
                }
                if (lblDoctorRole != null) {
                    lblDoctorRole.setText("Tenaga Medis Profesional");
                }
                if (lblDate != null) {
                    lblDate.setText("📅 " + LocalDate.now().format(DATE_FORMAT));
                }

                setupTableColumns();
                setupSearchListener();
                setupTableRowSelectionListener();
                startRealTimeClock();
                
                handleRefresh(); 
                showNoPanelSelected();
                logger.info("✅ Doctor Dashboard Initialized Successfully");

            } catch (Exception e) {
                logger.error("❌ Initialization Error: {}", e.getMessage(), e);
            }
        });
    }

    // ============= SIDEBAR NAVIGATION (FILTERING) =============

    /**
     * Filter untuk menampilkan hanya appointment hari ini dengan status CONFIRMED
     */
    @FXML 
    public void showAntreToday() {
        logger.info("📅 Filtering: Antrean Hari Ini (CONFIRMED)");
        try {
            if (txtSearch != null) {
                txtSearch.clear();
            }
            List<Appointment> today = allAppointmentList.stream()
                    .filter(a -> a.getTanggalJanji() != null)
                    .filter(a -> a.getTanggalJanji().toLocalDate().equals(LocalDate.now()))
                    .filter(a -> a.getStatus() == AppointmentStatus.CONFIRMED)
                    .collect(Collectors.toList());
            filteredAppointmentList.setAll(today);
            loadStatistics();
            logger.info("✅ Displaying {} appointments for today", today.size());
        } catch (Exception e) {
            logger.error("❌ Error filtering today's appointments: {}", e.getMessage());
        }
    }

    /**
     * Filter untuk menampilkan semua pasien yang sudah selesai diperiksa (status DONE)
     */
    @FXML 
    public void showRiwayatMedis() {
        logger.info("📁 Filtering: Riwayat Medis (DONE)");
        try {
            if (txtSearch != null) {
                txtSearch.clear();
            }
            List<Appointment> history = allAppointmentList.stream()
                    .filter(a -> a.getStatus() == AppointmentStatus.DONE)
                    .collect(Collectors.toList());
            filteredAppointmentList.setAll(history);
            loadStatistics();
            logger.info("✅ Displaying {} completed appointments", history.size());
        } catch (Exception e) {
            logger.error("❌ Error filtering medical history: {}", e.getMessage());
        }
    }

    /**
     * Refresh semua data dan menampilkan statistik terbaru
     */
    @FXML 
    public void showStatistik() {
        logger.info("📊 Refreshing Statistics & All Data");
        try {
            if (txtSearch != null) {
                txtSearch.clear();
            }
            handleRefresh();
            loadStatistics();
        } catch (Exception e) {
            logger.error("❌ Error refreshing statistics: {}", e.getMessage());
        }
    }

    /**
     * Handle logout dengan konfirmasi
     */
    @FXML 
    public void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Yakin ingin Logout?", ButtonType.YES, ButtonType.NO);
        alert.setTitle("Konfirmasi Logout");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                forceLogout();
            }
        });
    }

    /**
     * Navigate ke login screen dengan cara yang aman menggunakan Scene dari tblPasien
     * atau txtSearch sebagai fallback
     */
    private void forceLogout() {
        try {
            if (timelineForClock != null) {
                timelineForClock.stop();
                logger.info("✅ Timeline stopped");
            }
            UserSession.setUser(null);
            
            // Ambil Stage dari component yang pasti sudah diinisialisasi
            Stage stage = null;
            
            // Cara 1: Coba dari tblPasien (paling aman karena sudah di initialize)
            if (tblPasien != null && tblPasien.getScene() != null) {
                stage = (Stage) tblPasien.getScene().getWindow();
                logger.info("✅ Stage obtained from tblPasien");
            }
            // Cara 2: Coba dari txtSearch
            else if (txtSearch != null && txtSearch.getScene() != null) {
                stage = (Stage) txtSearch.getScene().getWindow();
                logger.info("✅ Stage obtained from txtSearch");
            }
            // Cara 3: Fallback ke Stage.getWindows()
            else if (!Stage.getWindows().isEmpty()) {
                stage = (Stage) Stage.getWindows().stream()
                        .filter(window -> window instanceof Stage)
                        .findFirst()
                        .orElse(null);
                logger.info("✅ Stage obtained from Stage.getWindows()");
            }
            
            if (stage == null) {
                logger.error("❌ Cannot obtain Stage for logout");
                return;
            }

            ClassPathResource res = new ClassPathResource("fxml/login.fxml");
            FXMLLoader loader = new FXMLLoader(res.getURL());
            loader.setControllerFactory(HealthyApplication.getContext()::getBean);
            Parent root = loader.load();
            stage.setScene(new Scene(root, 1400, 800));
            stage.setTitle("Health Care System - Login");
            stage.centerOnScreen();
            logger.info("✅ Navigated to Login Screen");
        } catch (Exception e) {
            logger.error("❌ Logout failed: {}", e.getMessage(), e);
        }
    }

    // ============= DATA MANAGEMENT =============

    /**
     * Load fresh data dari database dan filter berdasarkan doctor login
     */
    @FXML
    public void handleRefresh() {
        logger.info("🔄 Refreshing data from database");
        try {
            List<Appointment> all = appointmentRepository.findAll();
            
            // Filter by doctor name (case-insensitive)
            List<Appointment> doctorApts = all.stream()
                    .filter(a -> a.getNamaDokter() != null && a.getNamaDokter().equalsIgnoreCase(doctorName))
                    .collect(Collectors.toList());

            allAppointmentList.setAll(doctorApts);
            filteredAppointmentList.setAll(doctorApts);
            loadStatistics();
            logger.info("✅ Loaded {} appointments for doctor: {}", doctorApts.size(), doctorName);
        } catch (Exception e) {
            logger.error("❌ Refresh Error: {}", e.getMessage());
        }
    }

    /**
     * Update statistik di dashboard cards
     */
    private void loadStatistics() {
        try {
            long antrean = allAppointmentList.stream()
                    .filter(a -> a.getStatus() == AppointmentStatus.CONFIRMED)
                    .count();
            long selesai = allAppointmentList.stream()
                    .filter(a -> a.getStatus() == AppointmentStatus.DONE)
                    .count();
            long total = allAppointmentList.size();
            
            if (lblAntreAntrean != null) {
                lblAntreAntrean.setText(String.valueOf(antrean));
            }
            if (lblPasienSelesai != null) {
                lblPasienSelesai.setText(String.valueOf(selesai));
            }
            if (lblTotalKonsultasi != null) {
                lblTotalKonsultasi.setText(String.valueOf(total));
            }
            logger.info("📊 Statistics updated - Antrean: {}, Selesai: {}, Total: {}", antrean, selesai, total);
        } catch (Exception e) {
            logger.error("❌ LoadStatistics Error: {}", e.getMessage());
        }
    }

    // ============= TABLE SETUP =============

    /**
     * Setup kolom tabel dengan formatters
     */
    private void setupTableColumns() {
        try {
            // Kolom No (auto-increment)
            if (colNo != null) {
                colNo.setCellFactory(column -> new TableCell<>() {
                    @Override protected void updateItem(Integer item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty ? null : String.valueOf(getIndex() + 1));
                    }
                });
            }

            // Kolom Nama Pasien
            if (colPasien != null) {
                colPasien.setCellValueFactory(cellData -> {
                    if (cellData.getValue() != null && cellData.getValue().getPasien() != null) {
                        return new SimpleStringProperty(cellData.getValue().getPasien().getFullName());
                    }
                    return new SimpleStringProperty("Unknown");
                });
            }

            // Kolom Jam Janji
            if (colJam != null) {
                colJam.setCellValueFactory(cellData -> {
                    if (cellData.getValue() != null && cellData.getValue().getTanggalJanji() != null) {
                        return new SimpleStringProperty(cellData.getValue().getTanggalJanji().format(DATETIME_FORMAT));
                    }
                    return new SimpleStringProperty("-");
                });
            }

            // Kolom Keluhan
            if (colKeluhan != null) {
                colKeluhan.setCellValueFactory(new PropertyValueFactory<>("keluhan"));
            }

            // Kolom Status
            if (colStatus != null) {
                colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
            }

            setupActionColumn();
            
            if (tblPasien != null) {
                tblPasien.setItems(filteredAppointmentList);
            }
            logger.info("✅ Table columns setup completed");
        } catch (Exception e) {
            logger.error("❌ Error setting up table columns: {}", e.getMessage());
        }
    }

    /**
     * Setup action column dengan tombol Periksa
     */
    private void setupActionColumn() {
        try {
            if (colAksi == null) return;
            
            colAksi.setCellFactory(param -> new TableCell<>() {
                private final Button btn = new Button("🩺 Periksa");
                {
                    btn.setStyle("-fx-background-color: #0EA5E9; -fx-text-fill: white; -fx-cursor: hand; -fx-font-weight: bold;");
                    btn.setOnAction(e -> {
                        int index = getIndex();
                        if (index >= 0 && index < getTableView().getItems().size()) {
                            handlePeriksaButtonClick(getTableView().getItems().get(index));
                        }
                    });
                }
                @Override protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        int index = getIndex();
                        if (index >= 0 && index < getTableView().getItems().size()) {
                            Appointment apt = getTableView().getItems().get(index);
                            btn.setDisable(apt == null || apt.getStatus() != AppointmentStatus.CONFIRMED);
                            setGraphic(btn);
                        }
                    }
                }
            });
            logger.info("✅ Action column setup completed");
        } catch (Exception e) {
            logger.error("❌ Error setting up action column: {}", e.getMessage());
        }
    }

    // ============= LISTENERS & REAL-TIME FEATURES =============

    /**
     * Start real-time clock that updates every second
     */
    private void startRealTimeClock() {
        try {
            timelineForClock = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
                if (lblTime != null) {
                    lblTime.setText("🕐 " + LocalDateTime.now().format(TIME_FORMAT));
                }
            }));
            timelineForClock.setCycleCount(Timeline.INDEFINITE);
            timelineForClock.play();
            logger.info("✅ Real-time clock started");
        } catch (Exception e) {
            logger.error("❌ Error starting clock: {}", e.getMessage());
        }
    }

    /**
     * Setup search listener untuk real-time filtering pasien berdasarkan nama
     */
    private void setupSearchListener() {
        try {
            if (txtSearch == null) return;
            
            txtSearch.textProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal == null || newVal.isEmpty()) {
                    filteredAppointmentList.setAll(allAppointmentList);
                } else {
                    String filter = newVal.toLowerCase();
                    List<Appointment> filtered = allAppointmentList.stream()
                            .filter(a -> a.getPasien() != null && a.getPasien().getFullName() != null)
                            .filter(a -> a.getPasien().getFullName().toLowerCase().contains(filter))
                            .collect(Collectors.toList());
                    filteredAppointmentList.setAll(filtered);
                }
                logger.info("🔍 Search filtered to {} results", filteredAppointmentList.size());
            });
            logger.info("✅ Search listener setup completed");
        } catch (Exception e) {
            logger.error("❌ Error setting up search listener: {}", e.getMessage());
        }
    }

    /**
     * Setup listener untuk menampilkan detail pasien saat baris di tabel dipilih
     */
    private void setupTableRowSelectionListener() {
        try {
            if (tblPasien == null) return;
            
            tblPasien.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    showPatientDetailPanel(newVal);
                } else {
                    showNoPanelSelected();
                }
            });
            logger.info("✅ Table selection listener setup completed");
        } catch (Exception e) {
            logger.error("❌ Error setting up selection listener: {}", e.getMessage());
        }
    }

    // ============= SIDE PANEL MANAGEMENT =============

    /**
     * Display patient details in right side panel
     */
    private void showPatientDetailPanel(Appointment apt) {
        try {
            if (apt == null || apt.getPasien() == null) {
                showNoPanelSelected();
                return;
            }

            User patient = apt.getPasien();

            // Display nama pasien
            if (lblPanelNama != null) {
                lblPanelNama.setText(patient.getFullName() != null ? patient.getFullName() : "-");
            }

            // Display usia (placeholder - dapat di-enhance dengan field di User model)
            if (lblPanelUsia != null) {
                lblPanelUsia.setText("Data tidak tersedia");
            }

            // Display golongan darah
            if (lblPanelGoldar != null) {
                String bloodType = (patient.getBloodType() != null && !patient.getBloodType().isEmpty())
                        ? patient.getBloodType()
                        : "-";
                lblPanelGoldar.setText("🩸 " + bloodType);
            }

            // Display alergi
            if (txtAreaAlergi != null) {
                String allergies = (patient.getAllergies() != null && !patient.getAllergies().isEmpty())
                        ? patient.getAllergies()
                        : "Tidak ada alergi tercatat";
                txtAreaAlergi.setText(allergies);
            }

            // Display catatan medis (keluhan)
            if (txtAreaCatatanMedis != null) {
                String notes = (apt.getKeluhan() != null && !apt.getKeluhan().isEmpty())
                        ? apt.getKeluhan()
                        : "Belum ada catatan medis";
                txtAreaCatatanMedis.setText(notes);
            }

            // Show patient info panel, hide placeholder
            if (panelNoSelection != null) {
                panelNoSelection.setVisible(false);
                panelNoSelection.setManaged(false);
            }
            if (panelPatientInfo != null) {
                panelPatientInfo.setVisible(true);
                panelPatientInfo.setManaged(true);
            }
            
            logger.info("✅ Patient detail panel displayed for: {}", patient.getFullName());
        } catch (Exception e) {
            logger.error("❌ Error showing patient detail: {}", e.getMessage());
            showNoPanelSelected();
        }
    }

    /**
     * Hide patient info and show placeholder panel
     */
    private void showNoPanelSelected() {
        try {
            if (panelNoSelection != null) {
                panelNoSelection.setVisible(true);
                panelNoSelection.setManaged(true);
            }
            if (panelPatientInfo != null) {
                panelPatientInfo.setVisible(false);
                panelPatientInfo.setManaged(false);
            }
            logger.info("✅ Placeholder panel displayed");
        } catch (Exception e) {
            logger.error("❌ Error showing placeholder panel: {}", e.getMessage());
        }
    }

    // ============= MEDICAL ACTIONS =============

    /**
     * Handle click pada tombol Periksa - buka dialog input diagnosa
     */
    private void handlePeriksaButtonClick(Appointment apt) {
        try {
            if (apt == null || apt.getPasien() == null) {
                logger.warn("⚠️ Invalid appointment selected");
                return;
            }

            TextInputDialog dialog = new TextInputDialog(apt.getKeluhan() != null ? apt.getKeluhan() : "");
            dialog.setTitle("🩺 Pemeriksaan Medis");
            dialog.setHeaderText("Masukkan Diagnosa untuk " + apt.getPasien().getFullName());
            dialog.setContentText("Diagnosa:");
            
            dialog.showAndWait().ifPresent(result -> {
                if (result != null && !result.isEmpty()) {
                    apt.setKeluhan(result);
                    apt.setStatus(AppointmentStatus.DONE);
                    appointmentRepository.save(apt);
                    Platform.runLater(this::handleRefresh);
                    logger.info("✅ Diagnosa saved for: {}", apt.getPasien().getFullName());
                }
            });
        } catch (Exception e) {
            logger.error("❌ Error opening diagnosa dialog: {}", e.getMessage());
        }
    }

    /**
     * Clear search field dan refresh data
     */
    @FXML
    public void handleClearSearch() {
        try {
            if (txtSearch != null) {
                txtSearch.clear();
            }
            handleRefresh();
            logger.info("✅ Search cleared");
        } catch (Exception e) {
            logger.error("❌ Error clearing search: {}", e.getMessage());
        }
    }

    /**
     * Placeholder untuk menu settings
     */
    @FXML
    public void showSettings() {
        logger.info("⚙️ Settings clicked - Feature coming soon");
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Pengaturan");
        alert.setHeaderText("Pengaturan Profil");
        alert.setContentText("Fitur pengaturan profil akan segera hadir!");
        alert.showAndWait();
    }
}