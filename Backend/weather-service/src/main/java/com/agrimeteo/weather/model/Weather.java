package com.agrimeteo.weather.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

import java.time.LocalDateTime;

@RedisHash("weather")
public class Weather {

    @Id
    private Long id;

    @NotBlank(message = "La localisation est obligatoire")
    private String localisation;

    @DecimalMin(value = "-50.0", message = "La température doit être supérieure ou égale à -50°C")
    @DecimalMax(value = "60.0", message = "La température doit être inférieure ou égale à 60°C")
    private double temperature;

    @DecimalMin(value = "0.0", message = "L'humidité doit être supérieure ou égale à 0%")
    @DecimalMax(value = "100.0", message = "L'humidité doit être inférieure ou égale à 100%")
    private double humidite;

    @DecimalMin(value = "0.0", message = "La vitesse du vent doit être positive")
    private double vitesseVent;

    @NotBlank(message = "La description est obligatoire")
    private String description;

    private LocalDateTime dateHeure;

    public Weather() {
    }

    public Weather(Long id, String localisation, double temperature,
                   double humidite, double vitesseVent,
                   String description, LocalDateTime dateHeure) {
        this.id = id;
        this.localisation = localisation;
        this.temperature = temperature;
        this.humidite = humidite;
        this.vitesseVent = vitesseVent;
        this.description = description;
        this.dateHeure = dateHeure;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLocalisation() {
        return localisation;
    }

    public void setLocalisation(String localisation) {
        this.localisation = localisation;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public double getHumidite() {
        return humidite;
    }

    public void setHumidite(double humidite) {
        this.humidite = humidite;
    }

    public double getVitesseVent() {
        return vitesseVent;
    }

    public void setVitesseVent(double vitesseVent) {
        this.vitesseVent = vitesseVent;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(LocalDateTime dateHeure) {
        this.dateHeure = dateHeure;
    }
}