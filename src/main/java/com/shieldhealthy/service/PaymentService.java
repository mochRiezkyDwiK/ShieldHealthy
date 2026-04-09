package com.shieldhealthy.service;

import com.shieldhealthy.model.*;
import com.shieldhealthy.repository.AppointmentRepository;
import com.shieldhealthy.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final AppointmentRepository appointmentRepository;

    @Value("${payment.default-consultation-fee:100000}")
    private BigDecimal defaultConsultationFee;

    @Autowired
    public PaymentService(PaymentRepository paymentRepository, AppointmentRepository appointmentRepository) {
        this.paymentRepository = paymentRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public List<Payment> getPatientPayments(User patient) {
        return paymentRepository.findByAppointmentPatient(patient);
    }

    public List<Payment> getPendingPayments(User patient) {
        return paymentRepository.findByAppointmentPatient(patient).stream()
                .filter(p -> p.getStatus() == PaymentStatus.PENDING)
                .collect(Collectors.toList());
    }

    @Transactional
    public Payment confirmPayment(Long paymentId, String paymentMethod) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + paymentId));
        payment.setStatus(PaymentStatus.PAID);
        payment.setPaymentMethod(paymentMethod);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setReceiptNumber(generateReceiptNumber());
        return paymentRepository.save(payment);
    }

    @Transactional
    public Payment createPaymentForAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + appointmentId));

        Optional<Payment> existing = paymentRepository.findByAppointment(appointment);
        if (existing.isPresent()) {
            return existing.get();
        }

        BigDecimal fee = appointment.getDoctor().getConsultationFee();
        if (fee == null) {
            fee = defaultConsultationFee;
        }

        Payment payment = new Payment();
        payment.setAppointment(appointment);
        payment.setAmount(fee);
        payment.setStatus(PaymentStatus.PENDING);
        return paymentRepository.save(payment);
    }

    private String generateReceiptNumber() {
        return "RCPT" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
}
