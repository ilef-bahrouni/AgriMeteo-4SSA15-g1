package com.agrimeteo.pest.service;

import com.agrimeteo.pest.client.FieldClient;
import com.agrimeteo.pest.domain.*;
import com.agrimeteo.pest.exception.ConflictException;
import com.agrimeteo.pest.exception.ResourceNotFoundException;
import com.agrimeteo.pest.repository.*;
import com.agrimeteo.pest.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** CRUD des ravageurs, observations et traitements. */
@Service
@Transactional
@RequiredArgsConstructor
public class PestCatalogService {

    private final PestTypeRepository types;
    private final PestObservationRepository observations;
    private final TreatmentRepository treatments;
    private final FieldClient fieldClient;
    private final CurrentUser currentUser;

    public List<PestType> types() {
        return types.findAll();
    }

    public PestType type(Long id) {
        return types.findById(id).orElseThrow(() -> new ResourceNotFoundException("Ravageur " + id + " introuvable."));
    }

    public PestType createType(PestType type) {
        checkRange(type);
        if (types.existsByNameIgnoreCase(type.getName())) {
            throw new ConflictException("Ce ravageur existe deja.");
        }
        return types.save(type);
    }

    public PestType updateType(Long id, PestType data) {
        checkRange(data);
        type(id);
        data.setId(id);
        return types.save(data);
    }

    public void deleteType(Long id) {
        if (observations.existsByPestTypeId(id)) {
            throw new ConflictException("Ce ravageur est utilise par des observations.");
        }
        types.delete(type(id));
    }

    public List<PestObservation> observations() {
        return currentUser.isAdmin() ? observations.findAll() : observations.findByUserId(currentUser.id());
    }

    public PestObservation observation(Long id) {
        PestObservation o = observations.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Observation " + id + " introuvable."));
        currentUser.checkOwner(o.getUserId());
        return o;
    }

    public PestObservation saveObservation(Long id, PestObservation data) {
        if (id != null) {
            observation(id);
        }
        type(data.getPestTypeId());
        data.setId(id);
        data.setUserId(fieldClient.findById(data.getFieldId()).ownerId());
        if (data.getObservedAt() == null) {
            data.setObservedAt(LocalDate.now());
        }
        return observations.save(data);
    }

    public void deleteObservation(Long id) {
        observations.delete(observation(id));
    }

    public List<Treatment> treatments() {
        return currentUser.isAdmin() ? treatments.findAll() : treatments.findByUserId(currentUser.id());
    }

    public Treatment treatment(Long id) {
        Treatment t = treatments.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Traitement " + id + " introuvable."));
        currentUser.checkOwner(t.getUserId());
        return t;
    }

    public Treatment saveTreatment(Long id, Treatment data) {
        if (id != null) {
            treatment(id);
        }
        data.setId(id);
        data.setUserId(fieldClient.findById(data.getFieldId()).ownerId());
        if (data.getStatus() == null) {
            data.setStatus(TreatmentStatus.PLANNED);
        }
        return treatments.save(data);
    }

    public void deleteTreatment(Long id) {
        treatments.delete(treatment(id));
    }

    private static void checkRange(PestType type) {
        if (type.getMinTemperature() > type.getMaxTemperature()) {
            throw new IllegalArgumentException("minTemperature doit etre inferieure a maxTemperature.");
        }
    }
}
