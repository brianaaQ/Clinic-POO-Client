package org.example.entities;

import java.time.LocalDateTime;

public class Prescription {
    private Long id;
    private Long medicalRecordId;
    private String medication;
    private String dosage;
    private String duration;
    private String instructions;
    private LocalDateTime createdAt;

    // pemtru display
    private String patientName;
    private String doctorName;

    // Constructori
    public Prescription() {
        this.createdAt = LocalDateTime.now();
    }

    public Prescription(Long medicalRecordId, String medication, String dosage, String duration, String instructions) {
        this();
        this.medicalRecordId = medicalRecordId;
        this.medication = medication;
        this.dosage = dosage;
        this.duration = duration;
        this.instructions = instructions;
    }

    // Getteri si setteri
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getMedicalRecordId() {
        return medicalRecordId;
    }

    public void setMedicalRecordId(Long medicalRecordId) {
        this.medicalRecordId = medicalRecordId;
    }

    public String getMedication() {
        return medication;
    }

    public void setMedication(String medication) {
        this.medication = medication;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    @Override
    public String toString() {
        return "Prescription{medication='" + medication + "', dosage='" + dosage + "', duration='" + duration + "'}";
    }
}
