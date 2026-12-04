package com.example.vet_clinic.Controller;

import com.example.vet_clinic.DTO.MedicalHistoryDTO;
import com.example.vet_clinic.DTO.OwnerDTO;
import com.example.vet_clinic.DTO.PetDTO;
import com.example.vet_clinic.DTO.VetDTO;
import com.example.vet_clinic.service.PetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pets")
public class PetController {

    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    @PostMapping
    public ResponseEntity<PetDTO> postPet(
            @RequestBody @Valid PetDTO petDTO
    ) {
        System.out.println("Получен DTO: " + petDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(petService.savePet(petDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PetDTO> updatePet(
            @PathVariable Long id,
            @RequestBody @Valid PetDTO petDTO
    ) {
        PetDTO updatedPet = petService.updatePet(id, petDTO);
        return ResponseEntity.status(HttpStatus.OK)
                .body(updatedPet);
    }

    @PutMapping("/{petId}/owners/{ownerId}")
    public ResponseEntity<Void> addPetOwner(
            @PathVariable Long petId,
            @PathVariable Long ownerId
    ) {
        petService.addOwner(petId, ownerId);
        return ResponseEntity.status(HttpStatus.OK)
                .build();
    }

    @PutMapping("/{petId}/vet/{vetId}")
    public ResponseEntity<Void> addPetVet(
            @PathVariable Long petId,
            @PathVariable Long vetId
    ) {
        petService.addVet(petId, vetId);
        return ResponseEntity.status(HttpStatus.OK)
                .build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PetDTO> getPetById(
            @PathVariable Long id
    ) {
        PetDTO findPet = petService.petFindById(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(findPet);
    }

    @GetMapping
    public ResponseEntity<List<PetDTO>> getAllPets() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(petService.findAll());
    }

    @GetMapping("/{id}/owners")
    public ResponseEntity<List<OwnerDTO>> getAllPetOwners(
            @PathVariable Long id
    ) {
        List<OwnerDTO> allPetOwners = petService.findAllOwners(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(allPetOwners);
    }

    @GetMapping("/{id}/medical-history")
    public ResponseEntity<MedicalHistoryDTO> getMedicalHistory(@PathVariable Long id) {
        MedicalHistoryDTO history = petService.findMedicalHistory(id);
        if (history == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(history);
    }

    @PutMapping("/{id}/medical-history")
    public ResponseEntity<MedicalHistoryDTO> saveMedicalHistory(
            @PathVariable Long id,
            @RequestBody @Valid MedicalHistoryDTO dto
    ) {
        return ResponseEntity.ok(petService.saveMedicalHistory(id, dto));
    }

    @GetMapping("/{id}/vet")
    public ResponseEntity<VetDTO> getVet(
            @PathVariable Long id
    ) {
        VetDTO vet = petService.findVet(id);
        if (vet == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(vet);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePet(
            @PathVariable Long id
    ) {
        petService.deletePet(id);

        return ResponseEntity.ok()
                .build();
    }

}
