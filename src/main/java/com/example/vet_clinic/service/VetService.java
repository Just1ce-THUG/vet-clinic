package com.example.vet_clinic.service;

import com.example.vet_clinic.DTO.PetDTO;
import com.example.vet_clinic.DTO.VetDTO;
import com.example.vet_clinic.TransactionHelper;
import com.example.vet_clinic.entity.Pet;
import com.example.vet_clinic.entity.Vet;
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
public class VetService {

    private final SessionFactory sessionFactory;
    private final TransactionHelper transactionHelper;
    private final VetMapper vetMapper;
    private final PetMapper petMapper;

    public VetService(
            SessionFactory sessionFactory,
            TransactionHelper transactionHelper, VetMapper vetMapper,
            PetMapper petMapper
    ) {
        this.sessionFactory = sessionFactory;
        this.transactionHelper = transactionHelper;
        this.vetMapper = vetMapper;
        this.petMapper = petMapper;
    }

    public VetDTO saveVet(VetDTO vetDTO) {
        Vet vet = vetMapper.toEntity(vetDTO);

        return transactionHelper.executeInTransaction(session -> {
            session.persist(vet);
            return vetMapper.toDTO(vet);
        });
    }

    public VetDTO updateVet(Long id, VetDTO vetDTO) {
        return transactionHelper.executeInTransaction(session -> {
            Vet vet = requireVet(session, id);

            vet.setName(vetDTO.name());
            vet.setSpecialization(vetDTO.specialization());

            return vetMapper.toDTO(vet);
        });
    }

    public List<VetDTO> findAll() {
        try (Session session = sessionFactory.openSession()) {
            List<Vet> vets = session.createQuery(
                    "SELECT v FROM Vet v ORDER BY v.id",
                    Vet.class
            ).list();

            return vets.stream()
                    .map(vetMapper::toDTO)
                    .toList();
        }
    }

    public VetDTO vetFindById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            Vet vet = requireVet(session, id);
            return vetMapper.toDTO(vet);
        }
    }

    public void deleteVet(Long id) {
        transactionHelper.executeInTransaction(session -> {
            Vet vet = requireVet(session, id);

            // Сначала снимаем назначения, затем удаляем врача в той же транзакции.
            session.lock(vet, LockMode.PESSIMISTIC_WRITE);
            session.createMutationQuery("UPDATE Pet p SET p.vet = null WHERE p.vet.id = :vetId")
                    .setParameter("vetId", id)
                    .executeUpdate();

            session.remove(vet);
        });
    }

    public List<PetDTO> findAllPets(Long id) {
        try (Session session = sessionFactory.openSession()) {
            Vet vet = requireVet(session, id);

            return vet.getPetList().stream()
                    .map(petMapper::toDTO)
                    .toList();
        }
    }

    private Vet requireVet(Session session, Long id) {
        Vet vet = session.find(Vet.class, id);

        if (vet == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Ветеринар с id=" + id + " не найден"
            );
        }

        return vet;
    }

}