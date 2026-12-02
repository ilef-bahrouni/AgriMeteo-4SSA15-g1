package com.agrimeteo.sensorservice.simulator;

import com.agrimeteo.sensorservice.domain.Sensor;
import com.agrimeteo.sensorservice.domain.SensorStatus;
import com.agrimeteo.sensorservice.dto.MeasurementRequest;
import com.agrimeteo.sensorservice.repository.SensorRepository;
import com.agrimeteo.sensorservice.service.MeasurementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Simule des capteurs reels : une mesure par capteur ACTIF a intervalle regulier.
 * Desactivable avec sensor.simulator.enabled=false.
 * (Etape suivante du projet : remplacer par de vraies mesures recues via MQTT.)
 */
@Component
@ConditionalOnProperty(name = "sensor.simulator.enabled", havingValue = "true")
public class SensorSimulator {

    private static final Logger log = LoggerFactory.getLogger(SensorSimulator.class);

    private final SensorRepository sensorRepository;
    private final MeasurementService measurementService;

    public SensorSimulator(SensorRepository sensorRepository, MeasurementService measurementService) {
        this.sensorRepository = sensorRepository;
        this.measurementService = measurementService;
    }

    @Scheduled(initialDelay = 5000, fixedRateString = "${sensor.simulator.period-ms:30000}")
    public void tick() {
        for (Sensor s : sensorRepository.findByStatus(SensorStatus.ACTIF)) {
            double value = switch (s.getType()) {
                case HUMIDITE_SOL -> ThreadLocalRandom.current().nextDouble(10, 60);
                case TEMPERATURE_SOL -> ThreadLocalRandom.current().nextDouble(8, 35);
            };
            value = Math.round(value * 10) / 10.0;
            measurementService.record(s.getId(), new MeasurementRequest(value, null));
            log.debug("Mesure simulee : capteur {} = {} {}", s.getCode(), value, s.getType().getUnit());
        }
    }
}
