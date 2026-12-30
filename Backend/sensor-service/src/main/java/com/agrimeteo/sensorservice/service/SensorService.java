package com.agrimeteo.sensorservice.service;

import com.agrimeteo.sensorservice.client.FieldClient;
import com.agrimeteo.sensorservice.domain.Sensor;
import com.agrimeteo.sensorservice.domain.SensorStatus;
import com.agrimeteo.sensorservice.dto.SensorRequest;
import com.agrimeteo.sensorservice.dto.SensorResponse;
import com.agrimeteo.sensorservice.exception.ConflictException;
import com.agrimeteo.sensorservice.exception.ResourceNotFoundException;
import com.agrimeteo.sensorservice.messaging.EventPublisher;
import com.agrimeteo.sensorservice.messaging.SensorRegistered;
import com.agrimeteo.sensorservice.messaging.SensorStatusChanged;
import com.agrimeteo.sensorservice.repository.MeasurementRepository;
import com.agrimeteo.sensorservice.repository.SensorRepository;
import com.agrimeteo.sensorservice.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class SensorService {

    private final SensorRepository sensorRepository;
    private final MeasurementRepository measurementRepository;
    private final FieldClient fieldClient;
    private final EventPublisher publisher;
    private final CurrentUser currentUser;

    public SensorService(SensorRepository sensorRepository, MeasurementRepository measurementRepository,
                         FieldClient fieldClient, EventPublisher publisher, CurrentUser currentUser) {
        this.sensorRepository = sensorRepository;
        this.measurementRepository = measurementRepository;
        this.fieldClient = fieldClient;
        this.publisher = publisher;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<SensorResponse> findAll(String fieldId) {
        List<Sensor> sensors = currentUser.isAdmin() ? sensorRepository.findAll()
                : sensorRepository.findByOwnerId(currentUser.id());
        return sensors.stream()
                .filter(s -> fieldId == null || fieldId.equals(s.getFieldId()))
                .map(SensorResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public SensorResponse findById(Long id) {
        return SensorResponse.from(getOwned(id));
    }

    public SensorResponse create(SensorRequest req) {
        if (sensorRepository.existsByCode(req.code())) {
            throw new ConflictException("Un capteur avec le code '" + req.code() + "' existe deja.");
        }
        Sensor s = new Sensor();
        s.setOwnerId(fieldClient.findById(req.fieldId()).ownerId());
        apply(s, req);
        Sensor saved = sensorRepository.save(s);
        publisher.publish("sensor.registered", "SensorRegistered", new SensorRegistered(
                saved.getId(), saved.getCode(), saved.getType().name(), saved.getFieldId(), saved.getOwnerId()));
        return SensorResponse.from(saved);
    }

    public SensorResponse update(Long id, SensorRequest req) {
        Sensor s = getOwned(id);
        if (sensorRepository.existsByCodeAndIdNot(req.code(), id)) {
            throw new ConflictException("Un autre capteur utilise deja le code '" + req.code() + "'.");
        }
        if (!s.getFieldId().equals(req.fieldId())) {
            s.setOwnerId(fieldClient.findById(req.fieldId()).ownerId());
        }
        SensorStatus before = s.getStatus();
        apply(s, req);
        if (before != s.getStatus()) {
            publisher.publish("sensor.status.changed", "SensorStatusChanged", new SensorStatusChanged(s.getId(),
                    s.getCode(), s.getFieldId(), s.getOwnerId(), before.name(), s.getStatus().name()));
        }
        return SensorResponse.from(s);
    }

    /** Supprime le capteur et son historique de mesures. */
    public void delete(Long id) {
        Sensor s = getOwned(id);
        measurementRepository.deleteBySensorId(s.getId());
        sensorRepository.delete(s);
    }

    Sensor getOwned(Long id) {
        Sensor s = getEntity(id);
        currentUser.checkOwner(s.getOwnerId());
        return s;
    }

    Sensor getEntity(Long id) {
        return sensorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Capteur " + id + " introuvable."));
    }

    private void apply(Sensor s, SensorRequest req) {
        s.setCode(req.code());
        s.setType(req.type());
        s.setFieldId(req.fieldId());
        s.setStatus(req.status() != null ? req.status() : SensorStatus.ACTIF);
        s.setInstalledAt(req.installedAt() != null ? req.installedAt()
                : (s.getInstalledAt() != null ? s.getInstalledAt() : LocalDate.now()));
    }
}
