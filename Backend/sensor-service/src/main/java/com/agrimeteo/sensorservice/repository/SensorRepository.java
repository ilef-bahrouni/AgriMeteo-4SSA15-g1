package com.agrimeteo.sensorservice.repository;

import com.agrimeteo.sensorservice.domain.Sensor;
import com.agrimeteo.sensorservice.domain.SensorStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SensorRepository extends JpaRepository<Sensor, Long> {

    List<Sensor> findByFieldId(String fieldId);

    List<Sensor> findByOwnerId(String ownerId);

    List<Sensor> findByStatus(SensorStatus status);

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);
}
