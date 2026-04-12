package com.healthy.healthy.repository;

import com.healthy.healthy.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    
    // ==================== DOCTOR QUERIES ====================
    
    /**
     * ✅ Count total dokter berdasarkan role
     * SELECT COUNT(*) FROM users WHERE role = 'DOCTOR'
     */
    long countByRole(String role);
    
    /**
     * ✅ Count dokter aktif berdasarkan role dan status
     * SELECT COUNT(*) FROM users WHERE role = 'DOCTOR' AND status = 'ACTIVE'
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role AND u.status = :status")
    long countByRoleAndStatus(@Param("role") String role, @Param("status") String status);
    
    /**
     * ✅ Find semua dokter (role = DOCTOR)
     */
    @Query("SELECT u FROM User u WHERE u.role = 'DOCTOR' ORDER BY u.fullName ASC")
    List<User> findAllDoctors();
    
    /**
     * ✅ Find dokter berdasarkan specialization
     */
    @Query("SELECT u FROM User u WHERE u.role = 'DOCTOR' AND u.specialization = :specialization ORDER BY u.fullName ASC")
    List<User> findDoctorsBySpecialization(@Param("specialization") String specialization);
    
    /**
     * ✅ Find dokter berdasarkan status (ACTIVE/INACTIVE)
     */
    @Query("SELECT u FROM User u WHERE u.role = 'DOCTOR' AND u.status = :status ORDER BY u.fullName ASC")
    List<User> findDoctorsByStatus(@Param("status") String status);
    
    /**
     * ✅ Find dokter dengan specialization dan status
     */
    @Query("SELECT u FROM User u WHERE u.role = 'DOCTOR' AND u.specialization = :specialization AND u.status = :status ORDER BY u.fullName ASC")
    List<User> findDoctorsBySpecializationAndStatus(@Param("specialization") String specialization, @Param("status") String status);
    
    /**
     * ✅ Find dokter berdasarkan nama (search)
     */
    @Query("SELECT u FROM User u WHERE u.role = 'DOCTOR' AND LOWER(u.fullName) LIKE LOWER(CONCAT('%', :name, '%')) ORDER BY u.fullName ASC")
    List<User> searchDoctorsByName(@Param("name") String name);
}