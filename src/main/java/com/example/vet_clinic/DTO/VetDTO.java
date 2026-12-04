package com.example.vet_clinic.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Null;

public record VetDTO(
        @Null Long id,
        @NotBlank String name,
        @NotBlank String specialization
) {
}
