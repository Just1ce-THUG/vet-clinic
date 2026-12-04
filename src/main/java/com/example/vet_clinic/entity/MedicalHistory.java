package com.example.vet_clinic.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "medical_history")
public class MedicalHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "diagnosis", nullable = false)
    private String diagnosis;

    @Column(name = "drug")
    private String drug;

    @OneToOne
    @JoinColumn(name = "pet_id", referencedColumnName = "id")
    private Pet pet;

    public MedicalHistory() {
    }

    public MedicalHistory(
            String diagnosis,
            String drug
    ) {
        this.diagnosis = diagnosis;
        this.drug = drug;
    }

    public MedicalHistory(
            String diagnosis,
            String drug, Pet pet
    ) {
        this.diagnosis = diagnosis;
        this.drug = drug;
        this.pet = pet;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getDrug() {
        return drug;
    }

    public void setDrug(String drug) {
        this.drug = drug;
    }

    public Pet getPet() {
        return pet;
    }

    public void setPet(Pet pet) {
        this.pet = pet;
    }

    @Override
    public String toString() {
        return "MedicalHistory{" +
                "id=" + id +
                ", diagnosis='" + diagnosis + '\'' +
                ", drug='" + drug + '\'' +
                ", pet=" + pet +
                '}';
    }

}
