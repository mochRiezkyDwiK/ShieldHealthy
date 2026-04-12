package com.healthy.healthy.repository;

import com.healthy.healthy.model.Appointment;
import com.healthy.healthy.model.AppointmentStatus;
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

    // =========================================================================
    // 1. QUERY UMUM & PASIEN
    // =========================================================================

    List<Appointment> findByPasien(User pasien);
    
    List<Appointment> findByPasienId(Long pasienId);

    /** Ambil satu janji temu terakhir di tanggal tersebut */
    @Query("SELECT a FROM Appointment a " +
           "WHERE CAST(a.tanggalJanji AS DATE) = :date " +
           "ORDER BY a.nomorAntrean DESC")
    List<Appointment> _internalFindLastByDate(@Param("date") LocalDate date);

    default Optional<Appointment> findLastAppointmentByDate(LocalDate date) {
        return _internalFindLastByDate(date).stream().findFirst();
    }

    @Query("SELECT a FROM Appointment a " +
           "WHERE a.pasien = :pasien AND a.status = :status " +
           "ORDER BY a.tanggalJanji DESC")
    List<Appointment> findAppointmentsByStatus(@Param("pasien") User pasien, @Param("status") AppointmentStatus status);

    // =========================================================================
    // 2. QUERY ADMIN & STATISTIK (GLOBAL)
    // =========================================================================

    @Query("SELECT COUNT(a) FROM Appointment a WHERE CAST(a.tanggalJanji AS DATE) = :date")
    long countByTanggalJanji(@Param("date") LocalDate date);

    long countByStatus(AppointmentStatus status);

    @Query("SELECT COUNT(a) FROM Appointment a " +
           "WHERE a.status = :status " +
           "AND MONTH(CAST(a.tanggalJanji AS DATE)) = MONTH(CURRENT_DATE) " +
           "AND YEAR(CAST(a.tanggalJanji AS DATE)) = YEAR(CURRENT_DATE)")
    long countFinishedThisMonth(@Param("status") AppointmentStatus status);

    // =========================================================================
    // 3. QUERY REVENUE & FINANCIAL
    // =========================================================================

    @Query("SELECT COALESCE(SUM(a.biaya), 0.0) FROM Appointment a " +
           "WHERE a.paymentStatus = com.healthy.healthy.model.PaymentStatus.PAID")
    Double getTotalRevenueFromPaidAppointments();

    @Query("SELECT COALESCE(SUM(a.biaya), 0.0) FROM Appointment a " +
           "WHERE a.paymentStatus = com.healthy.healthy.model.PaymentStatus.PAID " +
           "AND CAST(a.tanggalJanji AS DATE) BETWEEN :monthStart AND :monthEnd")
    Double getTotalRevenueForPeriod(@Param("monthStart") LocalDate monthStart,
                                    @Param("monthEnd") LocalDate monthEnd);

    @Query("SELECT a.namaDokter, SUM(a.biaya) FROM Appointment a " +
           "WHERE a.paymentStatus = com.healthy.healthy.model.PaymentStatus.PAID " +
           "GROUP BY a.namaDokter ORDER BY SUM(a.biaya) DESC")
    List<Object[]> getRevenueByDoctor();

    // =========================================================================
    // 4. QUERY AKTIVITAS TERBARU (RECENT ACTIVITY)
    // =========================================================================

    /** JOIN FETCH sangat penting agar tidak kena LazyInitializationException di UI */
    @Query("SELECT a FROM Appointment a LEFT JOIN FETCH a.pasien ORDER BY a.tanggalJanji DESC")
    List<Appointment> findRecentActivities();

    /** Native Query sering bermasalah dengan pemetaan objek, JPQL lebih aman */
    @Query("SELECT a FROM Appointment a ORDER BY a.tanggalJanji DESC")
    List<Appointment> findRecentWithLimit(org.springframework.data.domain.Pageable pageable);

    // =========================================================================
    // 5. QUERY PENCARIAN (SEARCH)
    // =========================================================================

    @Query("SELECT a FROM Appointment a " +
           "LEFT JOIN FETCH a.pasien " +
           "WHERE LOWER(a.pasien.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(a.namaDokter) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "ORDER BY a.tanggalJanji DESC")
    List<Appointment> searchAppointmentsByKeyword(@Param("keyword") String keyword);

    @Query("SELECT a FROM Appointment a " +
           "LEFT JOIN FETCH a.pasien " +
           "WHERE (LOWER(a.pasien.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(a.namaDokter) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND a.status = :status " +
           "ORDER BY a.tanggalJanji DESC")
    List<Appointment> searchAppointmentsByKeywordAndStatus(@Param("keyword") String keyword,
                                                           @Param("status") AppointmentStatus status);

    // =========================================================================
    // 6. CONVENIENCE METHODS UNTUK CONTROLLER
    // =========================================================================

    /**
     * ✅ Convenience method untuk DiagnosisController
     * Cari appointment yang sudah DONE (selesai) untuk pasien tertentu
     */
    default List<Appointment> findDoneAppointmentsByPasien(User pasien) {
        return findAppointmentsByStatus(pasien, AppointmentStatus.DONE);
    }

    /**
     * ✅ Convenience method untuk PaymentController
     * Cari appointment yang status pembayaran UNPAID untuk pasien tertentu
     */
    @Query("SELECT a FROM Appointment a " +
           "WHERE a.pasien = :pasien AND a.paymentStatus = 'UNPAID' " +
           "ORDER BY a.tanggalJanji DESC")
    List<Appointment> findUnpaidAppointmentsByPasien(@Param("pasien") User pasien);

    // =========================================================================
    // 7. QUEUE NUMBER GENERATION (BookingManagementController)
    // =========================================================================

    /**
     * ✅ Find all confirmed appointments for a specific date
     * Used for generating next queue number
     */
    @Query("SELECT a FROM Appointment a " +
           "WHERE CAST(a.tanggalJanji AS DATE) = :date " +
           "AND a.status = :status " +
           "ORDER BY a.nomorAntrean ASC")
    List<Appointment> findByTanggalJanjiAndStatus(@Param("date") LocalDate date, 
                                                  @Param("status") AppointmentStatus status);
}