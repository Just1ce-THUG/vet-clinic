package com.example.vet_clinic.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pets")
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "kind", nullable = false)
    private String kind;

    @Column(name = "name", nullable = false)
    private String name;

    @OneToOne(mappedBy = "pet", cascade = CascadeType.REMOVE)
    private MedicalHistory medicalHistory;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vet_id", referencedColumnName = "id")
    private Vet vet;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "pet_owners",
            joinColumns = @JoinColumn(name = "pet_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "owner_id", referencedColumnName = "id")
    )
    private List<Owner> ownerList = new ArrayList<>();

    public Pet() {
    }

    public Pet(String kind, String name) {
        this.kind = kind;
        this.name = name;
    }

    /*public Pet(
            String kind,
            String name,
            Vet vet
    ) {
        this.kind = kind;
        this.name = name;
        this.vet = vet;
    }*/

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getKind() {
        return kind;
    }

    public void setKind(String kind) {
        this.kind = kind;
    }

    public MedicalHistory getMedicalHistory() {
        return medicalHistory;
    }

    public Vet getVet() {
        return vet;
    }

    public void setVet(Vet vet) {
        this.vet = vet;
    }

    @Override
    public String toString() {
        return "Pet{" +
                "id=" + id +
                ", kind='" + kind + '\'' +
                ", name='" + name + '\'' +
                '}';
    }

    public List<Owner> getOwnerList() {
        return ownerList;
    }

    public void setOwnerList(List<Owner> ownerList) {
        this.ownerList = ownerList;
    }
}
