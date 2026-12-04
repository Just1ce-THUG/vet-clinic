package com.example.vet_clinic.Controller;

import com.example.vet_clinic.DTO.MedicalHistoryDTO;
import com.example.vet_clinic.DTO.PetDTO;
import com.example.vet_clinic.service.MedicalHistoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medical-histories")
public class MedicalHistoryController {

    private final MedicalHistoryService medicalHistoryService;

    public MedicalHistoryController(
            MedicalHistoryService medicalHistoryService
    ) {
        this.medicalHistoryService = medicalHistoryService;
    }

    @PostMapping
    public ResponseEntity<MedicalHistoryDTO> postMedicalHistory(
            @RequestBody @Valid MedicalHistoryDTO dto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(medicalHistoryService.saveMedicalHistory(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicalHistoryDTO> updateMedicalHistory(
            @PathVariable Long id,
            @RequestBody @Valid MedicalHistoryDTO dto
    ) {
        return ResponseEntity.ok(
                medicalHistoryService.updateMedicalHistory(id, dto)
        );
    }

    @GetMapping
    public ResponseEntity<List<MedicalHistoryDTO>> getAll() {
        return ResponseEntity.ok(
                medicalHistoryService.findAll()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicalHistoryDTO> getById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                medicalHistoryService.findById(id)
        );
    }

    @GetMapping("/{id}/pet")
    public ResponseEntity<PetDTO> getPet(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                medicalHistoryService.findPet(id)
        );
    }
}