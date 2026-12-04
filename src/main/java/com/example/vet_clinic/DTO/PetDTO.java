package com.example.vet_clinic.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Null;

public record PetDTO(
        @Null Long id,
        @NotBlank String kind,
        @NotBlank String name
) {
}
