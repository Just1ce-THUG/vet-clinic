package com.example.vet_clinic.mapperDTO;

import com.example.vet_clinic.DTO.PetDTO;
import com.example.vet_clinic.DTO.VetDTO;
import com.example.vet_clinic.entity.Pet;
import com.example.vet_clinic.entity.Vet;
import org.springframework.stereotype.Component;

@Component
public class VetMapper {

    public VetDTO toDTO(Vet vet) {
        return new VetDTO(
                vet.getId(),
                vet.getName(),
                vet.getSpecialization()
        );
    }

    public Vet toEntity(VetDTO vetDTO) {
        return new Vet(
                vetDTO.name(),
                vetDTO.specialization()
        );
    }
}
