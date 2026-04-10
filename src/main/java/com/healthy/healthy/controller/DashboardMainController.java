package com.healthy.healthy.controller;

import com.healthy.healthy.model.Appointment;
import com.healthy.healthy.model.AppointmentStatus;
import com.healthy.healthy.model.PaymentStatus;
import com.healthy.healthy.model.UserSession;
import com.healthy.healthy.repository.AppointmentRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.text.Text;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * DashboardMainController mengelola konten utama dashboard
 * Menampilkan statistik dinamis berdasarkan data appointment user yang login
 */
@Component
public class DashboardMainController {

    // ============= FXML Components untuk Statistik =============
    @FXML private Label lblPendingCount;      // Menampilkan jumlah appointment PENDING
    @FXML private Label lblUnpaidTotal;       // Menampilkan total biaya pembayaran UNPAID
    @FXML private Text txtUnpaidInfo;         // Menampilkan info "Dari X appointment"
    @FXML private Label lblDoneCount;         // Menampilkan jumlah appointment DONE

    // ============= Repository Injection =============
    @Autowired
    private AppointmentRepository appointmentRepository;

    /**
     * Method initialize() dipanggil otomatis saat FXML file diload
     * Digunakan untuk inisialisasi dan menampilkan statistik dinamis
     */
    @FXML
    public void initialize() {
        try {
            // Cek apakah user sudah login
            if (UserSession.getUser() == null) {
                System.err.println("❌ User belum login!");
                setupEmptyStatistics();
                return;
            }

            // Cek apakah AppointmentRepository ter-inject dengan benar
            if (appointmentRepository == null) {
                System.err.println("❌ AppointmentRepository tidak ter-inject!");
                setupEmptyStatistics();
                return;
            }

            System.out.println("✓ DashboardMainController initialize() dipanggil");
            
            // Muat dan tampilkan statistik
            loadStatistics();
        } catch (Exception e) {
            System.err.println("❌ Error di initialize(): " + e.getMessage());
            e.printStackTrace();
            setupEmptyStatistics();
        }
    }

    /**
     * Method untuk menghitung dan menampilkan statistik dari appointment user
     * 
     * Statistik yang ditampilkan:
     * 1. Jumlah appointment dengan status PENDING
     * 2. Total biaya appointment dengan payment_status UNPAID
     * 3. Jumlah appointment dengan status DONE
     */
    private void loadStatistics() {
        try {
            // Dapatkan user yang sedang login
            var currentUser = UserSession.getUser();
            if (currentUser == null) {
                System.err.println("❌ User null di loadStatistics()");
                setupEmptyStatistics();
                return;
            }

            // Cek null repository
            if (appointmentRepository == null) {
                System.err.println("❌ AppointmentRepository null di loadStatistics()");
                setupEmptyStatistics();
                return;
            }
            
            // Ambil semua appointment milik user dari database
            List<Appointment> userAppointments = appointmentRepository.findByPasien(currentUser);
            
            if (userAppointments == null) {
                System.out.println("⚠ userAppointments return null");
                setupEmptyStatistics();
                return;
            }

            if (userAppointments.isEmpty()) {
                System.out.println("⚠ User belum memiliki appointment");
                setupEmptyStatistics();
                return;
            }

            // ========== STATISTIK 1: Hitung Appointment PENDING ==========
            long pendingCount = userAppointments.stream()
                    .filter(apt -> apt.getStatus() == AppointmentStatus.PENDING)
                    .count();
            
            if (lblPendingCount != null) {
                lblPendingCount.setText(String.valueOf(pendingCount));
            }
            System.out.println("✓ Appointment PENDING: " + pendingCount);

            // ========== STATISTIK 2: Hitung Total Biaya UNPAID ==========
            Double unpaidTotal = userAppointments.stream()
                    .filter(apt -> apt.getPaymentStatus() == PaymentStatus.UNPAID)
                    .mapToDouble(apt -> apt.getBiaya() != null ? apt.getBiaya() : 0.0)
                    .sum();
            
            // Hitung jumlah appointment dengan payment_status UNPAID
            long unpaidCount = userAppointments.stream()
                    .filter(apt -> apt.getPaymentStatus() == PaymentStatus.UNPAID)
                    .count();
            
            // Format jadiRupiah dengan separator
            String formattedTotal = String.format("Rp %,.0f", unpaidTotal);
            if (lblUnpaidTotal != null) {
                lblUnpaidTotal.setText(formattedTotal);
            }
            if (txtUnpaidInfo != null) {
                txtUnpaidInfo.setText(String.format("Dari %d appointment", unpaidCount));
            }
            
            System.out.println("✓ Total Pembayaran UNPAID: " + formattedTotal + " (" + unpaidCount + " appointment)");

            // ========== STATISTIK 3: Hitung Appointment DONE ==========
            long doneCount = userAppointments.stream()
                    .filter(apt -> apt.getStatus() == AppointmentStatus.DONE)
                    .count();
            
            if (lblDoneCount != null) {
                lblDoneCount.setText(String.valueOf(doneCount));
            }
            System.out.println("✓ Appointment DONE: " + doneCount);

        } catch (Exception e) {
            System.err.println("❌ Error saat memuat statistik: " + e.getMessage());
            e.printStackTrace();
            setupEmptyStatistics();
        }
    }

    /**
     * Method untuk setup statistik dengan nilai default (0)
     * Digunakan ketika user belum memiliki appointment atau terjadi error
     */
    private void setupEmptyStatistics() {
        try {
            if (lblPendingCount != null) lblPendingCount.setText("0");
            if (lblUnpaidTotal != null) lblUnpaidTotal.setText("Rp 0");
            if (txtUnpaidInfo != null) txtUnpaidInfo.setText("Dari 0 appointment");
            if (lblDoneCount != null) lblDoneCount.setText("0");
        } catch (Exception e) {
            System.err.println("❌ Error di setupEmptyStatistics(): " + e.getMessage());
        }
    }
}
