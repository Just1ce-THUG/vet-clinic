package com.example.vet_clinic.Controller;

import com.example.vet_clinic.DTO.PetDTO;
import com.example.vet_clinic.DTO.VetDTO;
import com.example.vet_clinic.service.VetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vets")
public class VetController {

    private final VetService vetService;

    public VetController(VetService vetService) {
        this.vetService = vetService;
    }

    @PostMapping
    public ResponseEntity<VetDTO> postVet(
            @RequestBody @Valid VetDTO vetDTO
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vetService.saveVet(vetDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VetDTO> updateVet(
            @PathVariable Long id,
            @RequestBody @Valid VetDTO vetDTO
    ) {
        return ResponseEntity.ok(
                vetService.updateVet(id, vetDTO)
        );
    }

    @GetMapping
    public ResponseEntity<List<VetDTO>> getAllVets() {
        return ResponseEntity.ok(vetService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VetDTO> getVetById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                vetService.vetFindById(id)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVet(
            @PathVariable Long id
    ) {
        vetService.deleteVet(id);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/pets")
    public ResponseEntity<List<PetDTO>> getAllVetPets(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                vetService.findAllPets(id)
        );
    }
}