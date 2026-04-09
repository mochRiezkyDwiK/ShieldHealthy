package com.shieldhealthy.repository;

import com.shieldhealthy.model.Appointment;
import com.shieldhealthy.model.Doctor;
import com.shieldhealthy.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatient(User patient);
    List<Appointment> findByDoctor(Doctor doctor);
    List<Appointment> findByDoctorAndAppointmentDate(Doctor doctor, LocalDate date);
    long countByDoctorAndAppointmentDate(Doctor doctor, LocalDate date);
}
