package com.example.vet_clinic.service;

import com.example.vet_clinic.DTO.MedicalHistoryDTO;
import com.example.vet_clinic.DTO.PetDTO;
import com.example.vet_clinic.TransactionHelper;
import com.example.vet_clinic.entity.MedicalHistory;
import com.example.vet_clinic.entity.Pet;
import com.example.vet_clinic.mapperDTO.MedicalHistoryMapper;
import com.example.vet_clinic.mapperDTO.PetMapper;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MedicalHistoryService {

    private final SessionFactory sessionFactory;
    private final TransactionHelper transactionHelper;
    private final MedicalHistoryMapper medicalHistoryMapper;
    private final PetMapper petMapper;

    public MedicalHistoryService(
            SessionFactory sessionFactory,
            TransactionHelper transactionHelper,
            MedicalHistoryMapper medicalHistoryMapper,
            PetMapper petMapper
    ) {
        this.sessionFactory = sessionFactory;
        this.transactionHelper = transactionHelper;
        this.medicalHistoryMapper = medicalHistoryMapper;
        this.petMapper = petMapper;
    }

    public MedicalHistoryDTO saveMedicalHistory(
            MedicalHistoryDTO dto
    ) {
        MedicalHistory history = medicalHistoryMapper.toEntity(dto);

        return transactionHelper.executeInTransaction(session -> {
            session.persist(history);
            return medicalHistoryMapper.toDTO(history);
        });
    }

    public MedicalHistoryDTO updateMedicalHistory(
            Long id,
            MedicalHistoryDTO dto
    ) {
        return transactionHelper.executeInTransaction(session -> {
            MedicalHistory history = requireMedicalHistory(session, id);

            history.setDiagnosis(dto.diagnosis());
            history.setDrug(dto.drug());

            return medicalHistoryMapper.toDTO(history);
        });
    }

    public List<MedicalHistoryDTO> findAll() {
        try (Session session = sessionFactory.openSession()) {
            List<MedicalHistory> histories = session.createQuery(
                    "SELECT h FROM MedicalHistory h ORDER BY h.id",
                    MedicalHistory.class
            ).list();

            return histories.stream()
                    .map(medicalHistoryMapper::toDTO)
                    .toList();
        }
    }

    public MedicalHistoryDTO findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            MedicalHistory history = requireMedicalHistory(session, id);

            return medicalHistoryMapper.toDTO(history);
        }
    }

    public PetDTO findPet(Long historyId) {
        try (Session session = sessionFactory.openSession()) {
            MedicalHistory history =
                    requireMedicalHistory(session, historyId);

            Pet pet = history.getPet();

            if (pet == null) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Медицинская история не назначена питомцу"
                );
            }

            return petMapper.toDTO(pet);
        }
    }

    private MedicalHistory requireMedicalHistory(
            Session session,
            Long id
    ) {
        MedicalHistory history =
                session.find(MedicalHistory.class, id);

        if (history == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Медицинская история с id=" + id + " не найдена"
            );
        }

        return history;
    }
}