package com.example.vet_clinic.service;

import com.example.vet_clinic.DTO.MedicalHistoryDTO;
import com.example.vet_clinic.DTO.OwnerDTO;
import com.example.vet_clinic.DTO.PetDTO;
import com.example.vet_clinic.DTO.VetDTO;
import com.example.vet_clinic.TransactionHelper;
import com.example.vet_clinic.entity.MedicalHistory;
import com.example.vet_clinic.entity.Pet;
import com.example.vet_clinic.entity.Vet;
import com.example.vet_clinic.mapperDTO.MedicalHistoryMapper;
import com.example.vet_clinic.mapperDTO.OwnerMapper;
import com.example.vet_clinic.mapperDTO.PetMapper;
import com.example.vet_clinic.mapperDTO.VetMapper;
import org.hibernate.LockMode;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PetService {

    private final SessionFactory sessionFactory;
    private final TransactionHelper transactionHelper;
    private final PetMapper petMapper;
    private final OwnerMapper ownerMapper;
    private final VetMapper vetMapper;
    private final MedicalHistoryMapper medicalHistoryMapper;

    public PetService(SessionFactory sessionFactory, TransactionHelper transactionHelper, PetMapper petMapper, OwnerMapper ownerMapper, VetMapper vetMapper, MedicalHistoryMapper medicalHistoryMapper) {
        this.sessionFactory = sessionFactory;
        this.transactionHelper = transactionHelper;
        this.petMapper = petMapper;
        this.ownerMapper = ownerMapper;
        this.vetMapper = vetMapper;
        this.medicalHistoryMapper = medicalHistoryMapper;
    }

    public PetDTO savePet(PetDTO petDTO) {
        Pet pet = petMapper.toEntity(petDTO);

        return transactionHelper.executeInTransaction(session -> {
            session.persist(pet);
            return petMapper.toDTO(pet);
        });
    }

    public void deletePet(Long id) {
        transactionHelper.executeInTransaction(session -> {
            Pet petToDelete = requirePet(session, id);
            session.remove(petToDelete);
        });
    }

    public PetDTO petFindById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            Pet findPet = requirePet(session, id);
            return petMapper.toDTO(findPet);
        }
    }

    public List<PetDTO> findAll() {
        try (Session session = sessionFactory.openSession()) {
            List<Pet> petsList = session
                    .createQuery("SELECT p FROM Pet p ORDER BY p.id", Pet.class)
                    .list();
            return petsList.stream()
                    .map(petMapper::toDTO)
                    .toList();
        }
    }

    public PetDTO updatePet(Long id, PetDTO pet) {
        return transactionHelper.executeInTransaction(session -> {
            Pet petToUpdate = requirePet(session, id);

            petToUpdate.setName(pet.name());
            petToUpdate.setKind(pet.kind());

            return petMapper.toDTO(petToUpdate);
        });
    }

    public void addOwner(Long pet_id, Long owner_id) {
        transactionHelper.executeInTransaction(session -> {
            String sql = """
                    INSERT INTO public.pet_owners (pet_id, owner_id)
                    VALUES (:pet_id, :owner_id);
                    """;
            session.createNativeQuery(sql, Void.class)
                    .setParameter("pet_id", pet_id)
                    .setParameter("owner_id", owner_id)
                    .executeUpdate();
        });
    }

    public List<OwnerDTO> findAllOwners(Long id) {
        try (Session session = sessionFactory.openSession()) {
            Pet pet = requirePet(session, id);
            return pet.getOwnerList().stream()
                    .map(ownerMapper::toDTO)
                    .toList();
        }
    }

    public VetDTO findVet(Long id) {
        try (Session session = sessionFactory.openSession()) {
            Pet pet = requirePet(session, id);
            Vet vet = pet.getVet();
            return vet == null ? null : vetMapper.toDTO(vet);
        }
    }

    public void addVet(Long petId, Long vetId) {
        transactionHelper.executeInTransaction(session -> {
            Pet pet = requirePet(session, petId);
            Vet vet = session.find(Vet.class, vetId);
            if (vet == null) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ветеринар с id=" + vetId + " не найден"
                );
            }
            // Поле Pet.vet управляет внешним ключом vet_id.
            pet.setVet(vet);
        });
    }

    public MedicalHistoryDTO findMedicalHistory(Long petId) {
        try (Session session = sessionFactory.openSession()) {
            Pet pet = requirePet(session, petId);
            MedicalHistory history = pet.getMedicalHistory();
            return history == null ? null : medicalHistoryMapper.toDTO(history);
        }
    }

    public MedicalHistoryDTO saveMedicalHistory(Long petId, MedicalHistoryDTO dto) {
        return transactionHelper.executeInTransaction(session -> {
            Pet pet = requirePet(session, petId);

            // Запросы на сохранение истории одного питомца выполняются по очереди.
            session.lock(pet, LockMode.PESSIMISTIC_WRITE);
            MedicalHistory history = session.createQuery(
                    "FROM MedicalHistory h WHERE h.pet.id = :petId",
                    MedicalHistory.class
            ).setParameter("petId", petId).uniqueResult();

            if (history == null) {
                history = new MedicalHistory(dto.diagnosis(), dto.drug(), pet);
                session.persist(history);
            } else {
                session.refresh(history);
                history.setDiagnosis(dto.diagnosis());
                history.setDrug(dto.drug());
            }
            return medicalHistoryMapper.toDTO(history);
        });
    }

    private Pet requirePet(Session session, Long id) {
        Pet pet = session.find(Pet.class, id);

        if (pet == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Питомец с id=" + id + " не найден"
            );
        }

        return pet;
    }
}
