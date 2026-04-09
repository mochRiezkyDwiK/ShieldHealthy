package com.healthy.healthy.controller;

import com.healthy.healthy.model.Appointment;
import com.healthy.healthy.model.User;
import com.healthy.healthy.model.UserSession;
import com.healthy.healthy.service.AppointmentService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

/**
 * BookingController mengelola form booking janji temu dokter
 * Mengambil input dari user dan menyimpan ke database menggunakan AppointmentService
 */
@Component
public class BookingController {
    
    // ============= FXML Components =============
    @FXML private ComboBox<String> comboSpecialist;
    @FXML private ComboBox<String> comboDoctor;
    @FXML private DatePicker datePicker;
    @FXML private TextArea txtSymptoms;
    @FXML private Button btnSubmitBooking;
    
    // ============= Ticket Area Components (NEW) =============
    @FXML private VBox ticketArea;
    @FXML private Label lblQueueNumber;
    @FXML private Label lblDoctorInfo;
    @FXML private Label lblEstimatedTime;
    
    // ============= Services (Dependency Injection) =============
    @Autowired
    private AppointmentService appointmentService;
    
    // ============= Data List =============
    // List dokter berdasarkan spesialis (simulasi data)
    private static final List<String> SPESIALIS_LIST = Arrays.asList(
        "Umum",
        "Gigi",
        "Jantung",
        "Kulit",
        "Saraf"
    );
    
    private static final java.util.Map<String, List<String>> DOKTER_BY_SPESIALIS = java.util.Map.ofEntries(
        java.util.Map.entry("Umum", Arrays.asList("Dr. Budi Santoso", "Dr. Siti Nurhaliza")),
        java.util.Map.entry("Gigi", Arrays.asList("Dr. Andi Wijaya", "Dr. Nur Azizah")),
        java.util.Map.entry("Jantung", Arrays.asList("Dr. Bambang Sutisna", "Dr. Dwi Suryanto")),
        java.util.Map.entry("Kulit", Arrays.asList("Dr. Eka Prasetya", "Dr. Farida Yudatama")),
        java.util.Map.entry("Saraf", Arrays.asList("Dr. Gita Mustika", "Dr. Hartono Putro"))
    );
    
    /**
     * Initialize method - dipanggil otomatis saat FXML dimuat
     * Inisialisasi ComboBox dan DatePicker dengan data default
     */
    @FXML
    public void initialize() {
        System.out.println("✓ BookingController initialized");
        
        try {
            // Set minimum date = hari ini, maksimal 30 hari ke depan
            datePicker.setDayCellFactory(picker -> new DateCell() {
                @Override
                public void updateItem(LocalDate date, boolean empty) {
                    super.updateItem(date, empty);
                    
                    // Disable tanggal sebelum hari ini
                    if (date.isBefore(LocalDate.now())) {
                        setDisable(true);
                        setStyle("-fx-background-color: #f0f0f0;");
                    }
                }
            });
            
            // Populate Spesialis ComboBox
            comboSpecialist.getItems().addAll(SPESIALIS_LIST);
            
            // Event listener untuk ComboBox Spesialis
            // Ketika spesialis dipilih, populate comboDoctor otomatis
            comboSpecialist.setOnAction(event -> handleSpecialistSelected());
            
            System.out.println("✓ ComboBox dan DatePicker sudah diinisialisasi");
            
        } catch (Exception e) {
            System.err.println("✗ Error saat initialize BookingController: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Event handler ketika user memilih spesialis
     * Secara otomatis populate comboDoctor dengan dokter sesuai spesialis yang dipilih
     */
    @FXML
    private void handleSpecialistSelected() {
        String selectedSpecialist = comboSpecialist.getValue();
        
        if (selectedSpecialist != null && !selectedSpecialist.isEmpty()) {
            // Clear ComboBox dokter terlebih dahulu
            comboDoctor.getItems().clear();
            
            // Ambil list dokter berdasarkan spesialis yang dipilih
            List<String> dokterList = DOKTER_BY_SPESIALIS.get(selectedSpecialist);
            
            if (dokterList != null && !dokterList.isEmpty()) {
                comboDoctor.getItems().addAll(dokterList);
                System.out.println("✓ Dokter untuk spesialis " + selectedSpecialist + " sudah dimuat");
            }
        }
    }
    
    /**
     * Event handler untuk tombol "Konfirmasi & Ambil Antrean"
     * 
     * Alur:
     * 1. Validasi semua input (tidak boleh kosong)
     * 2. Ambil user yang sedang login dari UserSession
     * 3. Buat object Appointment
     * 4. Simpan ke database menggunakan AppointmentService
     * 5. Tampilkan pesan sukses atau error
     */
    @FXML
    public void handleSubmitBooking() {
        try {
            // ============= VALIDASI INPUT =============
            String spesialis = comboSpecialist.getValue();
            String dokter = comboDoctor.getValue();
            LocalDate tanggalJanji = datePicker.getValue();
            String keluhan = txtSymptoms.getText();
            
            System.out.println("\n=== DEBUG: Form Input ===");
            System.out.println("Spesialis: " + spesialis);
            System.out.println("Dokter: " + dokter);
            System.out.println("Tanggal: " + tanggalJanji);
            System.out.println("Keluhan: " + (keluhan != null && !keluhan.isEmpty() ? "Ada" : "Kosong"));
            System.out.println("=======================\n");
            
            // Cek semua field terisi
            if (spesialis == null || spesialis.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Validasi Gagal", "Pilih spesialis terlebih dahulu!");
                return;
            }
            
            if (dokter == null || dokter.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Validasi Gagal", "Pilih dokter terlebih dahulu!");
                return;
            }
            
            if (tanggalJanji == null) {
                showAlert(Alert.AlertType.WARNING, "Validasi Gagal", "Pilih tanggal janji temu!");
                return;
            }
            
            if (keluhan == null || keluhan.trim().isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Validasi Gagal", "Jelaskan keluhan Anda!");
                return;
            }
            
            // ============= AMBIL USER YANG SEDANG LOGIN =============
            User pasienSaatIni = UserSession.getUser();
            
            System.out.println("\n=== DEBUG: User Session ===");
            if (pasienSaatIni != null) {
                System.out.println("User ID: " + pasienSaatIni.getId());
                System.out.println("User Name: " + pasienSaatIni.getFullName());
                System.out.println("Username: " + pasienSaatIni.getUsername());
            } else {
                System.out.println("User: NULL");
            }
            System.out.println("===========================\n");
            
            if (pasienSaatIni == null) {
                showAlert(Alert.AlertType.ERROR, "Error", "User belum login. Silakan login terlebih dahulu!");
                return;
            }
            
            if (pasienSaatIni.getId() == null) {
                showAlert(Alert.AlertType.ERROR, "Error", "User ID null. Silakan logout dan login kembali!");
                return;
            }
            
            // ============= BUAT OBJECT APPOINTMENT =============
            Appointment newAppointment = new Appointment();
            newAppointment.setNamaDokter(dokter);
            newAppointment.setTanggalJanji(tanggalJanji.atTime(LocalTime.of(10, 0))); // Default jam 10:00
            newAppointment.setKeluhan(keluhan.trim());
            newAppointment.setPasien(pasienSaatIni);
            // status akan di-set otomatis di constructor
            // nomorAntrean akan di-generate otomatis oleh AppointmentService
            
            System.out.println("✓ Appointment object siap untuk disimpan");
            
            // ============= SIMPAN KE DATABASE =============
            Appointment savedAppointment = appointmentService.bookingAppointment(newAppointment);
            
            // ============= TAMPILKAN TICKET ANTREAN =============
            displayTicket(savedAppointment, dokter);
            
            System.out.println("✓ Appointment berhasil disimpan:");
            System.out.println("  - ID: " + savedAppointment.getId());
            System.out.println("  - Nomor Antrean: A-" + String.format("%02d", savedAppointment.getNomorAntrean()));
            System.out.println("  - Dokter: " + dokter);
            System.out.println("  - Tanggal: " + tanggalJanji);
            System.out.println("  - Pasien: " + pasienSaatIni.getFullName());
            
        } catch (RuntimeException e) {
            System.err.println("✗ RuntimeException saat submit booking: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", e.getMessage());
        } catch (Exception e) {
            System.err.println("✗ Error saat submit booking: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", 
                "Terjadi kesalahan saat menyimpan booking: " + e.getMessage());
        }
    }
    
    /**
     * Helper method untuk menampilkan Alert Dialog
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    /**
     * Helper method untuk reset semua form field ke state awal
     */
    private void clearForm() {
        comboSpecialist.setValue(null);
        comboDoctor.getItems().clear();
        comboDoctor.setValue(null);
        datePicker.setValue(null);
        txtSymptoms.clear();
    }
    
    /**
     * Menampilkan tiket/struk antrean setelah booking berhasil
     * 
     * Langkah:
     * 1. Set label dengan data dari Appointment yang baru disimpan
     * 2. Hitung estimasi waktu berdasarkan nomor antrean
     * 3. Ubah visibility ticketArea menjadi true
     * 
     * @param appointment Objek Appointment yang baru disimpan ke database
     * @param dokter Nama dokter yang dipilih
     */
    private void displayTicket(Appointment appointment, String dokter) {
        try {
            if (appointment == null || appointment.getNomorAntrean() == null) {
                System.err.println("✗ Appointment atau nomorAntrean null");
                return;
            }
            
            // ============= SET LABEL NOMOR ANTREAN =============
            String nomorAntreanFormatted = String.format("A-%02d", appointment.getNomorAntrean());
            lblQueueNumber.setText(nomorAntreanFormatted);
            
            System.out.println("📝 Nomor Antrean: " + nomorAntreanFormatted);
            
            // ============= SET LABEL INFORMASI DOKTER =============
            lblDoctorInfo.setText(dokter);
            System.out.println("👨‍⚕️ Dokter: " + dokter);
            
            // ============= HITUNG DAN SET LABEL ESTIMASI WAKTU =============
            String estimatedTime = calculateEstimatedTime(appointment.getNomorAntrean());
            lblEstimatedTime.setText(estimatedTime);
            System.out.println("⏰ Estimasi Waktu: " + estimatedTime);
            
            // ============= UBAH VISIBILITY TICKET AREA =============
            // Hide form, show ticket
            ticketArea.setVisible(true);
            ticketArea.setManaged(true);
            
            System.out.println("✓ Ticket area ditampilkan");
            
        } catch (Exception e) {
            System.err.println("✗ Error saat display ticket: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Hitung estimasi waktu konsultasi berdasarkan nomor antrean
     * 
     * Logika:
     * - Jam mulai: 08:00 pagi
     * - Durasi per pasien: 15 menit
     * - Nomor antrean A-01 → 08:00-08:15 (nomor 1 = 0 * 15 menit)
     * - Nomor antrean A-02 → 08:15-08:30 (nomor 2 = 1 * 15 menit)
     * - Nomor antrean A-03 → 08:30-08:45 (nomor 3 = 2 * 15 menit)
     * - dst
     * 
     * @param nomorAntrean Nomor antrean (Integer, contoh: 1, 2, 3, dst)
     * @return String estimasi waktu (contoh: "Pukul 08:15 - 08:30 (Estimasi)")
     */
    private String calculateEstimatedTime(Integer nomorAntrean) {
        try {
            if (nomorAntrean == null || nomorAntrean <= 0) {
                return "Estimasi waktu tidak dapat dihitung";
            }
            
            // Waktu awal: 08:00
            int startHour = 8;
            int startMinute = 0;
            int durationPerPatient = 15; // menit per pasien
            
            // Hitung waktu konsultasi berdasarkan nomor antrean
            // Nomor antrean 1 = 0 menit dari jam 08:00
            // Nomor antrean 2 = 15 menit dari jam 08:00, dst
            int minutesFromStart = (nomorAntrean - 1) * durationPerPatient;
            
            // Konversi total menit menjadi jam dan menit
            int consultationStartMinute = (startMinute + minutesFromStart) % 60;
            int consultationStartHour = startHour + (startMinute + minutesFromStart) / 60;
            
            // Hitung waktu akhir konsultasi (mulai + durasi per pasien)
            int consultationEndMinute = (consultationStartMinute + durationPerPatient) % 60;
            int consultationEndHour = consultationStartHour + 
                ((consultationStartMinute + durationPerPatient) / 60);
            
            // Format waktu (Pukul HH:MM - HH:MM)
            String estimatedTime = String.format("Pukul %02d:%02d - %02d:%02d (Estimasi)",
                consultationStartHour, consultationStartMinute,
                consultationEndHour, consultationEndMinute);
            
            System.out.println("📊 Calculate: Nomor " + nomorAntrean + 
                " → Waktu " + estimatedTime);
            
            return estimatedTime;
            
        } catch (Exception e) {
            System.err.println("✗ Error saat calculate estimated time: " + e.getMessage());
            return "Estimasi waktu tidak dapat dihitung";
        }
    }
    
    /**
     * Event handler untuk tombol "Kembali ke Form" di ticket area
     * Hide ticket, show form, reset data
     */
    @FXML
    public void handleBackToForm() {
        try {
            System.out.println("🔄 Kembali ke form booking");
            
            // Hide ticket area
            ticketArea.setVisible(false);
            ticketArea.setManaged(false);
            
            // Clear form
            clearForm();
            
            System.out.println("✓ Form siap untuk booking berikutnya");
            
        } catch (Exception e) {
            System.err.println("✗ Error saat back to form: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
