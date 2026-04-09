package com.shieldhealthy.service;

import com.shieldhealthy.model.Appointment;
import com.shieldhealthy.model.Diagnosis;
import com.shieldhealthy.model.User;
import com.shieldhealthy.repository.AppointmentRepository;
import com.shieldhealthy.repository.DiagnosisRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class DiagnosisService {

    private final DiagnosisRepository diagnosisRepository;
    private final AppointmentRepository appointmentRepository;

    @Autowired
    public DiagnosisService(DiagnosisRepository diagnosisRepository, AppointmentRepository appointmentRepository) {
        this.diagnosisRepository = diagnosisRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public List<Diagnosis> getDiagnosisHistory(User patient) {
        return diagnosisRepository.findByPatient(patient);
    }

    @Transactional
    public Diagnosis addDiagnosis(Long appointmentId, String symptoms, String diagnosisText, String prescription, String notes) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + appointmentId));

        Diagnosis diagnosis = new Diagnosis();
        diagnosis.setAppointment(appointment);
        diagnosis.setPatient(appointment.getPatient());
        diagnosis.setDoctor(appointment.getDoctor());
        diagnosis.setSymptoms(symptoms);
        diagnosis.setDiagnosis(diagnosisText);
        diagnosis.setPrescription(prescription);
        diagnosis.setNotes(notes);

        return diagnosisRepository.save(diagnosis);
    }

    public Optional<Diagnosis> getDiagnosisByAppointment(Long appointmentId) {
        return appointmentRepository.findById(appointmentId)
                .flatMap(diagnosisRepository::findByAppointment);
    }
}
