package com.agrimeteo.sensorservice.domain;

public enum SensorType {
    HUMIDITE_SOL("%"),
    TEMPERATURE_SOL("°C"),
    HUMIDITE_AIR("%"),
    TEMPERATURE_AIR("°C");

    private final String unit;

    SensorType(String unit) {
        this.unit = unit;
    }

    public String getUnit() {
        return unit;
    }
}
