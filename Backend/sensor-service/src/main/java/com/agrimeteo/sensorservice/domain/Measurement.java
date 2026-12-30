package com.agrimeteo.sensorservice.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "measurements", indexes = {
        @Index(name = "idx_measurement_field_time", columnList = "field_id, measured_at"),
        @Index(name = "idx_measurement_sensor_time", columnList = "sensor_id, measured_at")
})
public class Measurement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "sensor_id")
    private Sensor sensor;

    /** Copie du fieldId du capteur pour interroger rapidement par parcelle. */
    @Column(name = "field_id", nullable = false)
    private String fieldId;

    @Column(name = "measure_value", nullable = false)
    private double value;

    @Column(nullable = false, length = 10)
    private String unit;

    @Column(name = "measured_at", nullable = false)
    private Instant measuredAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Sensor getSensor() { return sensor; }
    public void setSensor(Sensor sensor) { this.sensor = sensor; }
    public String getFieldId() { return fieldId; }
    public void setFieldId(String fieldId) { this.fieldId = fieldId; }
    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public Instant getMeasuredAt() { return measuredAt; }
    public void setMeasuredAt(Instant measuredAt) { this.measuredAt = measuredAt; }
}
