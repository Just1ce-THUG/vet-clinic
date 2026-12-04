package com.example.vet_clinic.mapperDTO;

import com.example.vet_clinic.DTO.OwnerDTO;
import com.example.vet_clinic.entity.Owner;
import org.springframework.stereotype.Component;

@Component
public class OwnerMapper {

    public OwnerDTO toDTO(Owner owner) {
        return new OwnerDTO(
                owner.getId(),
                owner.getName(),
                owner.getAge()
        );
    }

    public Owner toEntity(OwnerDTO ownerDTO) {
        return new Owner(
                ownerDTO.name(),
                ownerDTO.age()
        );
    }

}
