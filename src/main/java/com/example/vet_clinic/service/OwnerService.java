package com.example.vet_clinic.service;

import com.example.vet_clinic.DTO.OwnerDTO;
import com.example.vet_clinic.DTO.PetDTO;
import com.example.vet_clinic.TransactionHelper;
import com.example.vet_clinic.entity.Owner;
import com.example.vet_clinic.entity.Pet;
import com.example.vet_clinic.mapperDTO.OwnerMapper;
import com.example.vet_clinic.mapperDTO.PetMapper;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OwnerService {

    private final SessionFactory sessionFactory;
    private final TransactionHelper transactionHelper;
    private final OwnerMapper ownerMapper;
    private final PetMapper petMapper;

    public OwnerService(
            SessionFactory sessionFactory,
            TransactionHelper transactionHelper,
            OwnerMapper ownerMapper,
            PetMapper petMapper
    ) {
        this.sessionFactory = sessionFactory;
        this.transactionHelper = transactionHelper;
        this.ownerMapper = ownerMapper;
        this.petMapper = petMapper;
    }

    public OwnerDTO saveOwner(OwnerDTO ownerDTO) {
        Owner owner = ownerMapper.toEntity(ownerDTO);

        return transactionHelper.executeInTransaction(session -> {
            session.persist(owner);
            return ownerMapper.toDTO(owner);
        });
    }

    public OwnerDTO updateOwner(Long id, OwnerDTO ownerDTO) {
        return transactionHelper.executeInTransaction(session -> {
            Owner owner = requireOwner(session, id);

            owner.setName(ownerDTO.name());
            owner.setAge(ownerDTO.age());

            return ownerMapper.toDTO(owner);
        });
    }

    public List<OwnerDTO> findAll() {
        try (Session session = sessionFactory.openSession()) {
            List<Owner> owners = session.createQuery(
                    "SELECT o FROM Owner o ORDER BY o.id",
                    Owner.class
            ).list();

            return owners.stream()
                    .map(ownerMapper::toDTO)
                    .toList();
        }
    }

    public OwnerDTO ownerFindById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            Owner owner = requireOwner(session, id);
            return ownerMapper.toDTO(owner);
        }
    }

    public void deleteOwner(Long id) {
        transactionHelper.executeInTransaction(session -> {
            Owner owner = requireOwner(session, id);

            // Убираем связь с владельцем со стороны каждого питомца.
            for (Pet pet : owner.getPetList()) {
                pet.getOwnerList().removeIf(
                        linkedOwner -> id.equals(linkedOwner.getId())
                );
            }

            // Согласовываем обратную сторону связи в памяти.
            owner.getPetList().clear();

            session.remove(owner);
        });
    }

    public List<PetDTO> findAllPets(Long id) {
        try (Session session = sessionFactory.openSession()) {
            Owner owner = requireOwner(session, id);

            return owner.getPetList().stream()
                    .map(petMapper::toDTO)
                    .toList();
        }
    }

    private Owner requireOwner(Session session, Long id) {
        Owner owner = session.find(Owner.class, id);

        if (owner == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Владелец с id=" + id + " не найден"
            );
        }

        return owner;
    }
}