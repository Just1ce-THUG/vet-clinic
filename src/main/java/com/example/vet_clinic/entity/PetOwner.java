package com.example.vet_clinic.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "pets_owners")
public class PetOwner {

    @Id
    @ManyToMany
    @JoinColumn(name = "owner_id", referencedColumnName = "id")
    private Owner owner;

    @Id
    @ManyToMany
    @JoinColumn(name = "pet_id", referencedColumnName = "id")
    private Pet pet;

    public PetOwner() {
    }

    

    public Owner getOwner() {
        return owner;
    }

    public void setOwner(Owner owner) {
        this.owner = owner;
    }

    public Pet getPet() {
        return pet;
    }

    public void setPet(Pet pet) {
        this.pet = pet;
    }
}
