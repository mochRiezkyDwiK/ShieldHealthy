package com.healthy.healthy.service;

import com.healthy.healthy.model.Appointment;
import com.healthy.healthy.model.AppointmentStatus;
import com.healthy.healthy.model.User;
import com.healthy.healthy.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    /**
     * Generate nomor antrean otomatis (format: A-01, A-02, A-03, dst)
     * 
     * Logika:
     * 1. Cek database untuk nomor antrean terakhir di hari ini
     * 2. Jika ada, increment nomor (contoh: A-01 → A-02)
     * 3. Jika tidak ada (hari baru), mulai dari A-01
     * 
     * @return String dengan format A-XX (contoh: "A-01", "A-25", "A-99")
     * 
     * Contoh penggunaan:
     * String nomorAntrean = appointmentService.generateNomorAntrean();
     * // Output: "A-01" (hari baru) atau "A-05" (hari dengan 4 appointment sebelumnya)
     */
    public String generateNomorAntrean() {
        try {
            // Langkah 1: Cari appointment terakhir di hari ini
            LocalDate hariIni = LocalDate.now();
            Optional<Appointment> lastAppointmentOpt = 
                appointmentRepository.findLastAppointmentByDate(hariIni);
            
            int nomorBaru = 1; // Default: nomor pertama di hari baru
            
            // Langkah 2: Jika ada appointment di hari ini
            if (lastAppointmentOpt.isPresent()) {
                String nomorTerakhir = lastAppointmentOpt.get().getNomorAntrean().toString();
                
                // Extract angka dari format "A-01" atau jika langsung integer
                // Cari posisi digit terakhir
                String nomorString = nomorTerakhir.replaceAll("[^0-9]", ""); // Ambil hanya angka
                
                if (!nomorString.isEmpty()) {
                    int nomorTerakhirInt = Integer.parseInt(nomorString);
                    nomorBaru = nomorTerakhirInt + 1; // Increment
                }
            }
            
            // Langkah 3: Format dengan padding zero (A-01, A-02, ..., A-99)
            String nomorAntrean = String.format("A-%02d", nomorBaru);
            
            System.out.println("✓ Nomor antrean terbaru: " + nomorAntrean);
            return nomorAntrean;
            
        } catch (Exception e) {
            System.err.println("✗ Error saat generate nomor antrean: " + e.getMessage());
            e.printStackTrace();
            // Return default jika error
            return "A-01";
        }
    }
    
    // Simpan booking janji temu baru dengan nomor antrean otomatis
    /**
     * Booking appointment baru dan otomatis assign nomor antrean
     * 
     * @param appointment object Appointment (tanpa nomorAntrean, akan di-generate otomatis)
     * @return Appointment yang sudah disimpan ke database dengan nomor antrean
     * @throws IllegalArgumentException jika appointment atau user null
     */
    public Appointment bookingAppointment(Appointment appointment) {
        try {
            // Validasi input
            if (appointment == null) {
                throw new IllegalArgumentException("Appointment tidak boleh null");
            }
            
            if (appointment.getPasien() == null) {
                throw new IllegalArgumentException("Pasien tidak boleh null. User harus login terlebih dahulu!");
            }
            
            if (appointment.getNamaDokter() == null || appointment.getNamaDokter().isEmpty()) {
                throw new IllegalArgumentException("Nama dokter harus diisi");
            }
            
            if (appointment.getTanggalJanji() == null) {
                throw new IllegalArgumentException("Tanggal janji harus diisi");
            }
            
            if (appointment.getKeluhan() == null || appointment.getKeluhan().isEmpty()) {
                throw new IllegalArgumentException("Keluhan harus diisi");
            }
            
            // Generate nomor antrean otomatis
            String nomorAntreanString = generateNomorAntrean();
            int nomorAntreanInt = Integer.parseInt(nomorAntreanString.replace("A-", ""));
            appointment.setNomorAntrean(nomorAntreanInt);
            
            // Pastikan status PENDING (double check)
            if (appointment.getStatus() == null) {
                appointment.setStatus(AppointmentStatus.PENDING);
            }
            
            // Debug log sebelum save
            System.out.println("\n=== DEBUG: Saving Appointment ===");
            System.out.println("Nama Dokter: " + appointment.getNamaDokter());
            System.out.println("Tanggal Janji: " + appointment.getTanggalJanji());
            System.out.println("Nomor Antrean: " + appointment.getNomorAntrean());
            System.out.println("Status: " + appointment.getStatus());
            System.out.println("Keluhan: " + appointment.getKeluhan());
            System.out.println("Pasien: " + (appointment.getPasien() != null ? appointment.getPasien().getFullName() : "NULL"));
            System.out.println("Pasien ID: " + (appointment.getPasien() != null ? appointment.getPasien().getId() : "NULL"));
            System.out.println("==============================\n");
            
            // Simpan ke database
            Appointment savedAppointment = appointmentRepository.save(appointment);
            
            System.out.println("✓ Appointment berhasil disimpan dengan ID: " + savedAppointment.getId());
            return savedAppointment;
            
        } catch (Exception e) {
            System.err.println("✗ Error saat booking appointment:");
            System.err.println("   Error Type: " + e.getClass().getSimpleName());
            System.err.println("   Error Message: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Gagal menyimpan booking: " + e.getMessage(), e);
        }
    }
    
    // Cari janji temu berdasarkan ID
    public Optional<Appointment> getAppointmentById(Long id) {
        return appointmentRepository.findById(id);
    }
    
    // Cari semua janji temu pasien
    public List<Appointment> getAppointmentsByPasien(User pasien) {
        return appointmentRepository.findByPasien(pasien);
    }
    
    // Cari semua janji temu pasien berdasarkan ID
    public List<Appointment> getAppointmentsByPasienId(Long pasienId) {
        return appointmentRepository.findByPasienId(pasienId);
    }
    
    // Dapatkan semua janji temu
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }
    
    // Update janji temu
    public Appointment updateAppointment(Appointment appointment) {
        return appointmentRepository.save(appointment);
    }
    
    // Hapus janji temu
    public void deleteAppointment(Long id) {
        appointmentRepository.deleteById(id);
    }
}
