package com.example.vet_clinic.mapperDTO;

import com.example.vet_clinic.DTO.PetDTO;
import com.example.vet_clinic.entity.Pet;
import org.springframework.stereotype.Component;

@Component
public class PetMapper {

    public PetDTO toDTO(Pet pet) {
        return new PetDTO(
                pet.getId(),
                pet.getKind(),
                pet.getName()
        );
    }

    public Pet toEntity(PetDTO petDTO) {
        return new Pet(
                petDTO.kind(),
                petDTO.name()
        );
    }

}
