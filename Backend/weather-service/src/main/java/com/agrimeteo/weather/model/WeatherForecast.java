package com.agrimeteo.weather.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "weather_forecasts", uniqueConstraints = @UniqueConstraint(columnNames = {"field_id", "forecast_date"}))
public class WeatherForecast {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "field_id", nullable = false)
    private String fieldId;
    @Column(name = "forecast_date", nullable = false)
    private LocalDate date;
    private Double temperatureMin;
    private Double temperatureMax;
    private Double pluie;
    private Double ventMax;
    private String source;

    protected WeatherForecast() {
    }

    public WeatherForecast(String fieldId, LocalDate date, Double temperatureMin, Double temperatureMax,
                           Double pluie, Double ventMax, String source) {
        this.fieldId = fieldId;
        this.date = date;
        this.temperatureMin = temperatureMin;
        this.temperatureMax = temperatureMax;
        this.pluie = pluie;
        this.ventMax = ventMax;
        this.source = source;
    }

    public Long getId() { return id; }
    public String getFieldId() { return fieldId; }
    public LocalDate getDate() { return date; }
    public Double getTemperatureMin() { return temperatureMin; }
    public Double getTemperatureMax() { return temperatureMax; }
    public Double getPluie() { return pluie; }
    public Double getVentMax() { return ventMax; }
    public String getSource() { return source; }
}
