package com.agrimeteo.sensorservice.service;

import com.agrimeteo.sensorservice.domain.Measurement;
import com.agrimeteo.sensorservice.domain.Sensor;
import com.agrimeteo.sensorservice.domain.SensorStatus;
import com.agrimeteo.sensorservice.domain.SensorType;
import com.agrimeteo.sensorservice.dto.FieldConditionsResponse;
import com.agrimeteo.sensorservice.dto.MeasurementRequest;
import com.agrimeteo.sensorservice.dto.MeasurementResponse;
import com.agrimeteo.sensorservice.exception.ConflictException;
import com.agrimeteo.sensorservice.messaging.EventPublisher;
import com.agrimeteo.sensorservice.messaging.SensorReadingRecorded;
import com.agrimeteo.sensorservice.security.CurrentUser;
import com.agrimeteo.sensorservice.exception.ResourceNotFoundException;
import com.agrimeteo.sensorservice.repository.MeasurementRepository;
import com.agrimeteo.sensorservice.repository.SensorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MeasurementService {

    private final MeasurementRepository measurementRepository;
    private final SensorRepository sensorRepository;
    private final SensorService sensorService;
    private final EventPublisher publisher;
    private final CurrentUser currentUser;

    public MeasurementService(MeasurementRepository measurementRepository,
                              SensorRepository sensorRepository,
                              SensorService sensorService,
                              EventPublisher publisher,
                              CurrentUser currentUser) {
        this.publisher = publisher;
        this.currentUser = currentUser;
        this.measurementRepository = measurementRepository;
        this.sensorRepository = sensorRepository;
        this.sensorService = sensorService;
    }

    /** Mesure envoyee par l'API : le capteur doit appartenir a l'utilisateur. */
    public MeasurementResponse record(Long sensorId, MeasurementRequest req) {
        return save(sensorService.getOwned(sensorId), sensorId, req);
    }

    /** Mesure du simulateur interne (pas d'utilisateur connecte). */
    public MeasurementResponse recordSimulated(Long sensorId, MeasurementRequest req) {
        return save(sensorService.getEntity(sensorId), sensorId, req);
    }

    private MeasurementResponse save(Sensor sensor, Long sensorId, MeasurementRequest req) {
        if (sensor.getStatus() != SensorStatus.ACTIF) {
            throw new ConflictException("Le capteur " + sensorId + " n'est pas ACTIF : il ne peut pas envoyer de mesure.");
        }
        Measurement m = new Measurement();
        m.setSensor(sensor);
        m.setFieldId(sensor.getFieldId());
        m.setValue(req.value());
        m.setUnit(sensor.getType().getUnit());
        m.setMeasuredAt(req.measuredAt() != null ? req.measuredAt() : Instant.now());
        Measurement saved = measurementRepository.save(m);
        publisher.publish("sensor.reading.recorded", "SensorReadingRecorded", new SensorReadingRecorded(
                sensorId, sensor.getType().name(), saved.getFieldId(), sensor.getOwnerId(), saved.getValue(),
                saved.getUnit(), saved.getMeasuredAt()));
        return MeasurementResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public MeasurementResponse findById(Long id) {
        return measurementRepository.findById(id)
                .map(m -> {
                    currentUser.checkOwner(m.getSensor().getOwnerId());
                    return MeasurementResponse.from(m);
                })
                .orElseThrow(() -> new ResourceNotFoundException("Mesure " + id + " introuvable."));
    }

    @Transactional(readOnly = true)
    public List<MeasurementResponse> historyBySensor(Long sensorId, Instant from, Instant to) {
        sensorService.getOwned(sensorId); // 404 si absent, 403 s'il appartient a un autre
        Instant[] range = range(from, to);
        return measurementRepository
                .findBySensorIdAndMeasuredAtBetweenOrderByMeasuredAtAsc(sensorId, range[0], range[1])
                .stream().map(MeasurementResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MeasurementResponse> historyByField(String fieldId, Instant from, Instant to) {
        Instant[] range = range(from, to);
        sensorRepository.findByFieldId(fieldId).forEach(s -> currentUser.checkOwner(s.getOwnerId()));
        return measurementRepository
                .findByFieldIdAndMeasuredAtBetweenOrderByMeasuredAtAsc(fieldId, range[0], range[1])
                .stream().map(MeasurementResponse::from).toList();
    }

    /** Dernieres valeurs connues d'une parcelle : utilise par Irrigation Service. */
    @Transactional(readOnly = true)
    public FieldConditionsResponse latestForField(String fieldId) {
        List<Sensor> sensors = sensorRepository.findByFieldId(fieldId).stream()
                .filter(s -> s.getStatus() == SensorStatus.ACTIF)
                .toList();
        if (sensors.isEmpty()) {
            throw new ResourceNotFoundException("Aucun capteur actif sur la parcelle " + fieldId + ".");
        }
        currentUser.checkOwner(sensors.getFirst().getOwnerId());
        Optional<Measurement> moisture = latestOfType(sensors, SensorType.HUMIDITE_SOL);
        Optional<Measurement> temperature = latestOfType(sensors, SensorType.TEMPERATURE_SOL);
        Instant measuredAt = moisture.map(Measurement::getMeasuredAt)
                .or(() -> temperature.map(Measurement::getMeasuredAt))
                .orElse(null);
        return new FieldConditionsResponse(fieldId,
                moisture.map(Measurement::getValue).orElse(null),
                temperature.map(Measurement::getValue).orElse(null),
                latestOfType(sensors, SensorType.HUMIDITE_AIR).map(Measurement::getValue).orElse(null),
                latestOfType(sensors, SensorType.TEMPERATURE_AIR).map(Measurement::getValue).orElse(null),
                measuredAt);
    }

    private Optional<Measurement> latestOfType(List<Sensor> sensors, SensorType type) {
        return sensors.stream()
                .filter(s -> s.getType() == type)
                .map(s -> measurementRepository.findFirstBySensorIdOrderByMeasuredAtDesc(s.getId()))
                .flatMap(Optional::stream)
                .max(Comparator.comparing(Measurement::getMeasuredAt));
    }

    /** Par defaut : les dernieres 24 h. */
    private Instant[] range(Instant from, Instant to) {
        Instant end = (to != null) ? to : Instant.now();
        Instant start = (from != null) ? from : end.minus(24, ChronoUnit.HOURS);
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("'from' doit etre anterieur a 'to'.");
        }
        return new Instant[]{start, end};
    }
}
