package com.healthy.healthy.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
public class Appointment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "nama_dokter", nullable = false)
    private String namaDokter;
    
    @Column(name = "tanggal_janji", nullable = false)
    private LocalDateTime tanggalJanji;
    
    @Column(name = "nomor_antrean", nullable = false)
    private Integer nomorAntrean;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AppointmentStatus status;
    
    @Column(name = "keluhan", nullable = false, columnDefinition = "TEXT")
    private String keluhan;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User pasien;
    
    // ============= Payment Fields =============
    @Column(name = "biaya")
    private Double biaya; // Biaya konsultasi (default: 150000)
    
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status")
    private PaymentStatus paymentStatus; // Status pembayaran
    
    // Constructor
    public Appointment() {
        this.status = AppointmentStatus.PENDING; // Set default appointment status
        this.paymentStatus = PaymentStatus.UNPAID; // Set default payment status
        this.biaya = 150000.0; // Default biaya Rp 150.000
    }
    
    public Appointment(String namaDokter, LocalDateTime tanggalJanji, Integer nomorAntrean, 
                       String keluhan, User pasien) {
        this.namaDokter = namaDokter;
        this.tanggalJanji = tanggalJanji;
        this.nomorAntrean = nomorAntrean;
        this.keluhan = keluhan;
        this.pasien = pasien;
        this.status = AppointmentStatus.PENDING;
    }
    
    // Getter & Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getNamaDokter() { return namaDokter; }
    public void setNamaDokter(String namaDokter) { this.namaDokter = namaDokter; }
    
    public LocalDateTime getTanggalJanji() { return tanggalJanji; }
    public void setTanggalJanji(LocalDateTime tanggalJanji) { this.tanggalJanji = tanggalJanji; }
    
    public Integer getNomorAntrean() { return nomorAntrean; }
    public void setNomorAntrean(Integer nomorAntrean) { this.nomorAntrean = nomorAntrean; }
    
    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }
    
    public String getKeluhan() { return keluhan; }
    public void setKeluhan(String keluhan) { this.keluhan = keluhan; }
    
    public User getPasien() { return pasien; }
    public void setPasien(User pasien) { this.pasien = pasien; }
    
    // ============= Payment Getter & Setter =============
    public Double getBiaya() { return biaya; }
    public void setBiaya(Double biaya) { this.biaya = biaya; }
    
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
}
