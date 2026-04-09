package com.shieldhealthy.repository;

import com.shieldhealthy.model.Appointment;
import com.shieldhealthy.model.Diagnosis;
import com.shieldhealthy.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DiagnosisRepository extends JpaRepository<Diagnosis, Long> {
    List<Diagnosis> findByPatient(User patient);
    Optional<Diagnosis> findByAppointment(Appointment appointment);
}
