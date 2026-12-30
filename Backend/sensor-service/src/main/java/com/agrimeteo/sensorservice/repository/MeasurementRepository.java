package com.agrimeteo.sensorservice.repository;

import com.agrimeteo.sensorservice.domain.Measurement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface MeasurementRepository extends JpaRepository<Measurement, Long> {

    List<Measurement> findBySensorIdAndMeasuredAtBetweenOrderByMeasuredAtAsc(Long sensorId, Instant from, Instant to);

    List<Measurement> findByFieldIdAndMeasuredAtBetweenOrderByMeasuredAtAsc(String fieldId, Instant from, Instant to);

    Optional<Measurement> findFirstBySensorIdOrderByMeasuredAtDesc(Long sensorId);

    void deleteBySensorId(Long sensorId);
}
