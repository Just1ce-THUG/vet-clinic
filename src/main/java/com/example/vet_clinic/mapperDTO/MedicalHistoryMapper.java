package com.example.vet_clinic.mapperDTO;

import com.example.vet_clinic.DTO.MedicalHistoryDTO;
import com.example.vet_clinic.DTO.OwnerDTO;
import com.example.vet_clinic.entity.MedicalHistory;
import com.example.vet_clinic.entity.Owner;
import org.springframework.stereotype.Component;

@Component
public class MedicalHistoryMapper {

    public MedicalHistoryDTO toDTO(MedicalHistory medicalHistory) {
        return new MedicalHistoryDTO(
                medicalHistory.getId(),
                medicalHistory.getDiagnosis(),
                medicalHistory.getDrug()
        );
    }

    public MedicalHistory toEntity(MedicalHistoryDTO medicalHistoryDTO) {
        return new MedicalHistory(
                medicalHistoryDTO.diagnosis(),
                medicalHistoryDTO.drug()
        );
    }

}
