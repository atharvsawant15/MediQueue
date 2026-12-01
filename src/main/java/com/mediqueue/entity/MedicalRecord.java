
package com.mediqueue.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "medical_records")
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @NotBlank(message = "Diagnosis is required")
    @Size(max = 500)
    @Column(nullable = false, length = 500)
    private String diagnosis;

    @NotBlank(message = "Symptoms are required")
    @Size(max = 1000)
    @Column(nullable = false, length = 1000)
    private String symptoms;

    @Size(max = 1000)
    @Column(name = "prescribed_medicines", length = 1000)
    private String prescribedMedicines;

    @NotBlank(message = "Treatment details are required")
    @Size(max = 1000)
    @Column(nullable = false, length = 1000)
    private String treatment;

    @Size(max = 2000)
    @Column(name = "doctor_notes", length = 2000)
    private String doctorNotes;

    @Column(nullable = false, updatable = false)
    private LocalDateTime recordDate;

    public MedicalRecord() {}

    @PrePersist
    protected void onCreate() {
        recordDate = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }

    public String getPrescribedMedicines() { return prescribedMedicines; }
    public void setPrescribedMedicines(String prescribedMedicines) {
        this.prescribedMedicines = prescribedMedicines;
    }

    public String getTreatment() { return treatment; }
    public void setTreatment(String treatment) { this.treatment = treatment; }

    public String getDoctorNotes() { return doctorNotes; }
    public void setDoctorNotes(String doctorNotes) { this.doctorNotes = doctorNotes; }

    public LocalDateTime getRecordDate() { return recordDate; }
}
