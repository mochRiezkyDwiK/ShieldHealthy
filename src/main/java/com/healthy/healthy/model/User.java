package com.healthy.healthy.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    private String fullName;
    private String role; // PATIENT, DOCTOR, ADMIN
    
    // ============= Profile Fields =============
    @Column(name = "phone_number")
    private String phoneNumber;
    
    @Column(name = "birth_date")
    private LocalDate birthDate;
    
    private String gender; // MALE, FEMALE, OTHER
    
    @Column(columnDefinition = "TEXT")
    private String address;
    
    // ============= Medical Information Fields =============
    @Column(name = "blood_type")
    private String bloodType; // A, B, AB, O
    
    @Column(columnDefinition = "TEXT")
    private String allergies; // Catatan alergi
    
    @Column(name = "medical_notes", columnDefinition = "TEXT")
    private String medicalNotes; // Catatan kesehatan lainnya
    
    // ============= Doctor Fields =============
    @Column(name = "specialization")
    private String specialization; // Spesialisasi dokter: Umum, Gigi, Spesialis Anak, dll
    
    @Column(name = "sip_number")
    private String sipNumber; // Nomor SIP (Surat Izin Praktik)
    
    @Column(name = "status")
    private String status; // ACTIVE, INACTIVE
    
    @Column(name = "experience_years")
    private Integer experienceYears; // Tahun pengalaman praktek
    
    // Getter & Setter (Wajib ada biar Spring bisa baca datanya)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    // ============= Profile Getters & Setters =============
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    // ============= Medical Information Getters & Setters =============
    public String getBloodType() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }
    
    public String getAllergies() { return allergies; }
    public void setAllergies(String allergies) { this.allergies = allergies; }
    
    public String getMedicalNotes() { return medicalNotes; }
    public void setMedicalNotes(String medicalNotes) { this.medicalNotes = medicalNotes; }
    
    // ============= Doctor Fields Getters & Setters =============
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    
    public String getSipNumber() { return sipNumber; }
    public void setSipNumber(String sipNumber) { this.sipNumber = sipNumber; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public Integer getExperienceYears() { return experienceYears; }
    public void setExperienceYears(Integer experienceYears) { this.experienceYears = experienceYears; }
}