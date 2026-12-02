package com.agrimeteo.sensorservice.service;

import com.agrimeteo.sensorservice.domain.Sensor;
import com.agrimeteo.sensorservice.domain.SensorStatus;
import com.agrimeteo.sensorservice.dto.SensorRequest;
import com.agrimeteo.sensorservice.dto.SensorResponse;
import com.agrimeteo.sensorservice.exception.ConflictException;
import com.agrimeteo.sensorservice.exception.ResourceNotFoundException;
import com.agrimeteo.sensorservice.repository.MeasurementRepository;
import com.agrimeteo.sensorservice.repository.SensorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class SensorService {

    private final SensorRepository sensorRepository;
    private final MeasurementRepository measurementRepository;

    public SensorService(SensorRepository sensorRepository, MeasurementRepository measurementRepository) {
        this.sensorRepository = sensorRepository;
        this.measurementRepository = measurementRepository;
    }

    @Transactional(readOnly = true)
    public List<SensorResponse> findAll(Long fieldId) {
        List<Sensor> sensors = (fieldId == null)
                ? sensorRepository.findAll()
                : sensorRepository.findByFieldId(fieldId);
        return sensors.stream().map(SensorResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public SensorResponse findById(Long id) {
        return SensorResponse.from(getEntity(id));
    }

    public SensorResponse create(SensorRequest req) {
        if (sensorRepository.existsByCode(req.code())) {
            throw new ConflictException("Un capteur avec le code '" + req.code() + "' existe deja.");
        }
        // TODO (integration Mohamed) : verifier via OpenFeign que la parcelle req.fieldId() existe -> 404 sinon
        Sensor s = new Sensor();
        apply(s, req);
        return SensorResponse.from(sensorRepository.save(s));
    }

    public SensorResponse update(Long id, SensorRequest req) {
        Sensor s = getEntity(id);
        if (sensorRepository.existsByCodeAndIdNot(req.code(), id)) {
            throw new ConflictException("Un autre capteur utilise deja le code '" + req.code() + "'.");
        }
        apply(s, req);
        return SensorResponse.from(s);
    }

    /** Supprime le capteur et son historique de mesures. */
    public void delete(Long id) {
        Sensor s = getEntity(id);
        measurementRepository.deleteBySensorId(s.getId());
        sensorRepository.delete(s);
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
