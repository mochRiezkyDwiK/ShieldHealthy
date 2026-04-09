package com.shieldhealthy.service;

import com.shieldhealthy.model.Appointment;
import com.shieldhealthy.model.AppointmentStatus;
import com.shieldhealthy.model.Doctor;
import com.shieldhealthy.model.User;
import com.shieldhealthy.repository.AppointmentRepository;
import com.shieldhealthy.repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    @Autowired
    public AppointmentService(AppointmentRepository appointmentRepository, DoctorRepository doctorRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
    }

    @Transactional
    public Appointment bookAppointment(User patient, Long doctorId, LocalDate date, String notes) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found: " + doctorId));

        long existingCount = appointmentRepository.countByDoctorAndAppointmentDate(doctor, date);
        int queueNumber = (int) existingCount + 1;

        final int CONSULTATION_DURATION_MINUTES = 15;
        LocalTime baseTime = LocalTime.of(8, 0);
        LocalTime estimatedTime = baseTime.plusMinutes((long) (queueNumber - 1) * CONSULTATION_DURATION_MINUTES);

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(date);
        appointment.setAppointmentTime(estimatedTime);
        appointment.setQueueNumber(queueNumber);
        appointment.setStatus(AppointmentStatus.PENDING);
        appointment.setEstimatedTime(estimatedTime);
        appointment.setNotes(notes);

        return appointmentRepository.save(appointment);
    }

    public List<Appointment> getPatientAppointments(User patient) {
        return appointmentRepository.findByPatient(patient);
    }

    @Transactional
    public void cancelAppointment(Long appointmentId, User patient) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + appointmentId));
        if (!appointment.getPatient().getId().equals(patient.getId())) {
            throw new IllegalArgumentException("Cannot cancel another patient's appointment");
        }
        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new IllegalArgumentException("Can only cancel PENDING appointments");
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
    }

    @Transactional
    public Appointment confirmAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + appointmentId));
        appointment.setStatus(AppointmentStatus.CONFIRMED);
        return appointmentRepository.save(appointment);
    }

    @Transactional
    public Appointment completeAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + appointmentId));
        appointment.setStatus(AppointmentStatus.COMPLETED);
        return appointmentRepository.save(appointment);
    }

    public Optional<Appointment> getAppointmentById(Long id) {
        return appointmentRepository.findById(id);
    }
}
