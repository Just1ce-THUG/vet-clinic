package com.example.vet_clinic.Controller;

import com.example.vet_clinic.DTO.OwnerDTO;
import com.example.vet_clinic.DTO.PetDTO;
import com.example.vet_clinic.service.OwnerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/owners")
public class OwnerController {

    private final OwnerService ownerService;

    public OwnerController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @PostMapping
    public ResponseEntity<OwnerDTO> postOwner(
            @RequestBody @Valid OwnerDTO ownerDTO
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ownerService.saveOwner(ownerDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OwnerDTO> updateOwner(
            @PathVariable Long id,
            @RequestBody @Valid OwnerDTO ownerDTO
    ) {
        return ResponseEntity.ok(
                ownerService.updateOwner(id, ownerDTO)
        );
    }

    @GetMapping
    public ResponseEntity<List<OwnerDTO>> getAllOwners() {
        return ResponseEntity.ok(ownerService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OwnerDTO> getOwnerById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                ownerService.ownerFindById(id)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOwner(
            @PathVariable Long id
    ) {
        ownerService.deleteOwner(id);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/pets")
    public ResponseEntity<List<PetDTO>> getAllOwnerPets(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                ownerService.findAllPets(id)
        );
    }
}