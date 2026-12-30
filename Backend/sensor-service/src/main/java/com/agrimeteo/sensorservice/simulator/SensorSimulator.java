package com.agrimeteo.sensorservice.simulator;

import com.agrimeteo.sensorservice.domain.Measurement;
import com.agrimeteo.sensorservice.domain.Sensor;
import com.agrimeteo.sensorservice.domain.SensorStatus;
import com.agrimeteo.sensorservice.dto.MeasurementRequest;
import com.agrimeteo.sensorservice.repository.MeasurementRepository;
import com.agrimeteo.sensorservice.repository.SensorRepository;
import com.agrimeteo.sensorservice.service.MeasurementService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Remplace les capteurs physiques : une mesure par capteur ACTIF a intervalle regulier,
 * qui varie doucement autour de la precedente. Desactivable avec sensor.simulator.enabled=false.
 */
@Component
@ConditionalOnProperty(name = "sensor.simulator.enabled", havingValue = "true")
public class SensorSimulator {

    private final SensorRepository sensors;
    private final MeasurementRepository measurements;
    private final MeasurementService service;

    public SensorSimulator(SensorRepository sensors, MeasurementRepository measurements, MeasurementService service) {
        this.sensors = sensors;
        this.measurements = measurements;
        this.service = service;
    }

    @Scheduled(initialDelay = 15000, fixedRateString = "${sensor.simulator.period-ms:30000}")
    public void tick() {
        for (Sensor s : sensors.findByStatus(SensorStatus.ACTIF)) {
            double[] range = switch (s.getType()) {
                case HUMIDITE_SOL -> new double[]{10, 60, 38};
                case TEMPERATURE_SOL -> new double[]{8, 35, 20};
                case HUMIDITE_AIR -> new double[]{25, 95, 60};
                case TEMPERATURE_AIR -> new double[]{5, 42, 24};
            };
            double previous = measurements.findFirstBySensorIdOrderByMeasuredAtDesc(s.getId())
                    .map(Measurement::getValue).orElse(range[2]);
            double value = Math.clamp(previous + ThreadLocalRandom.current().nextDouble(-1.5, 1.5), range[0], range[1]);
            service.recordSimulated(s.getId(), new MeasurementRequest(Math.round(value * 10) / 10.0, null));
        }
    }
}
