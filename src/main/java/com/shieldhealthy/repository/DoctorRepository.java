package com.shieldhealthy.repository;

import com.shieldhealthy.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    List<Doctor> findByIsAvailableTrue();
    List<Doctor> findBySpecializationContainingIgnoreCase(String specialization);
}
