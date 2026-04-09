package com.shieldhealthy.repository;

import com.shieldhealthy.model.Payment;
import com.shieldhealthy.model.Appointment;
import com.shieldhealthy.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByAppointment(Appointment appointment);
    List<Payment> findByAppointmentPatient(User patient);
}
