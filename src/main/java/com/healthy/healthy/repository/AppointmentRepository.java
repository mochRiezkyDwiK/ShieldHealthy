package com.healthy.healthy.repository;

import com.healthy.healthy.model.Appointment;
import com.healthy.healthy.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    // Cari semua janji temu berdasarkan pasien
    List<Appointment> findByPasien(User pasien);
    
    // Cari semua janji temu berdasarkan pasien ID
    List<Appointment> findByPasienId(Long pasienId);
    
    /**
     * Cari appointment dengan nomor antrean terbesar pada tanggal tertentu
     * Gunakan CAST untuk mengkonversi tanggal dari LocalDateTime
     * 
     * @param date tanggal yang dicari (contoh: LocalDate.now())
     * @return Optional berisi appointment dengan nomorAntrean tertinggi di hari itu
     */
    @Query("SELECT a FROM Appointment a " +
           "WHERE CAST(a.tanggalJanji AS DATE) = :date " +
           "ORDER BY a.nomorAntrean DESC " +
           "LIMIT 1")
    Optional<Appointment> findLastAppointmentByDate(@Param("date") LocalDate date);
    
    /**
     * Cari semua appointment pasien yang sudah selesai (status = DONE)
     * Digunakan untuk menampilkan riwayat diagnosa
     * 
     * @param pasien User pasien yang login
     * @return List appointment dengan status DONE, urut dari terbaru ke terlama
     */
    @Query("SELECT a FROM Appointment a " +
           "WHERE a.pasien = :pasien AND a.status = 'DONE' " +
           "ORDER BY a.tanggalJanji DESC")
    List<Appointment> findDoneAppointmentsByPasien(@Param("pasien") User pasien);
    
    /**
     * Cari semua appointment pasien yang sudah selesai berdasarkan pasien ID
     * 
     * @param pasienId ID pasien
     * @return List appointment dengan status DONE
     */
    @Query("SELECT a FROM Appointment a " +
           "WHERE a.pasien.id = :pasienId AND a.status = 'DONE' " +
           "ORDER BY a.tanggalJanji DESC")
    List<Appointment> findDoneAppointmentsByPasienId(@Param("pasienId") Long pasienId);
    
    /**
     * Cari semua appointment pasien yang belum dibayar (payment status = UNPAID)
     * Digunakan untuk menampilkan daftar pembayaran yang tertunda
     * 
     * @param pasien User pasien yang login
     * @return List appointment dengan paymentStatus UNPAID, urut dari terbaru ke terlama
     */
    @Query("SELECT a FROM Appointment a " +
           "WHERE a.pasien = :pasien AND a.paymentStatus = 'UNPAID' " +
           "ORDER BY a.tanggalJanji DESC")
    List<Appointment> findUnpaidAppointmentsByPasien(@Param("pasien") User pasien);
    
    /**
     * Cari semua appointment pasien yang belum dibayar berdasarkan pasien ID
     * 
     * @param pasienId ID pasien
     * @return List appointment dengan paymentStatus UNPAID
     */
    @Query("SELECT a FROM Appointment a " +
           "WHERE a.pasien.id = :pasienId AND a.paymentStatus = 'UNPAID' " +
           "ORDER BY a.tanggalJanji DESC")
    List<Appointment> findUnpaidAppointmentsByPasienId(@Param("pasienId") Long pasienId);
}
