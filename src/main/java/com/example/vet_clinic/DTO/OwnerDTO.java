package com.example.vet_clinic.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;

public record OwnerDTO(
        @Null Long id,
        @NotBlank String name,
        @NotNull Integer age
) {
}
