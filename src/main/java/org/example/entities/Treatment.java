package org.example.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Treatment {
    private Long id;
    private Long medicalRecordId;
    private String treatmentName;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDateTime createdAt;

    // pentru display
    private String patientName;
    private String doctorName;

    // Constructori
    public Treatment() {
        this.createdAt = LocalDateTime.now();
    }

    public Treatment(Long medicalRecordId, String treatmentName, String description, LocalDate startDate, LocalDate endDate) {
        this();
        this.medicalRecordId = medicalRecordId;
        this.treatmentName = treatmentName;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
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

    public String getTreatmentName() {
        return treatmentName;
    }

    public void setTreatmentName(String treatmentName) {
        this.treatmentName = treatmentName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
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
        return "Treatment{treatmentName='" + treatmentName + "', description='" + description + "', startDate=" + startDate + ", endDate=" + endDate + "}";
    }
}
