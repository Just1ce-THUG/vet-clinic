package com.example.vet_clinic.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Null;

public record MedicalHistoryDTO(
        @Null Long id,
        @NotBlank String diagnosis,
        @NotBlank String drug
) {
}
