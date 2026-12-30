package com.agrimeteo.weather.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "weather")
public class Weather {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank(message = "La localisation est obligatoire")
    @Size(max = 255, message = "La localisation ne doit pas dépasser 255 caractères")
    private String localisation;

    @NotNull(message = "La température est obligatoire")
    @DecimalMin(value = "-50.0", message = "La température doit être supérieure ou égale à -50°C")
    @DecimalMax(value = "60.0", message = "La température doit être inférieure ou égale à 60°C")
    private Double temperature;

    @NotNull(message = "L'humidité est obligatoire")
    @DecimalMin(value = "0.0", message = "L'humidité doit être supérieure ou égale à 0%")
    @DecimalMax(value = "100.0", message = "L'humidité doit être inférieure ou égale à 100%")
    private Double humidite;

    @NotNull(message = "La vitesse du vent est obligatoire")
    @DecimalMin(value = "0.0", message = "La vitesse du vent doit être positive")
    private Double vitesseVent;

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères")
    private String description;

    private LocalDateTime dateHeure;

    /** Parcelle concernee (null pour un releve saisi a la main). Pas de cle etrangere : autre base. */
    private String fieldId;

    private String userId;

    @DecimalMin(value = "0.0", message = "La pluie doit etre positive")
    private Double pluie;

    /** OPEN_METEO, SIMULATION ou MANUEL : on sait toujours d'ou vient la donnee. */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String source = "MANUEL";

    public Weather() {
    }

    public Weather(Long id, String localisation, Double temperature,
                   Double humidite, Double vitesseVent,
                   String description, LocalDateTime dateHeure) {
        this.id = id;
        this.localisation = localisation;
        this.temperature = temperature;
        this.humidite = humidite;
        this.vitesseVent = vitesseVent;
        this.description = description;
        this.dateHeure = dateHeure;
    }

    public String getFieldId() {
        return fieldId;
    }

    public void setFieldId(String fieldId) {
        this.fieldId = fieldId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Double getPluie() {
        return pluie;
    }

    public void setPluie(Double pluie) {
        this.pluie = pluie;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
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

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Double getHumidite() {
        return humidite;
    }

    public void setHumidite(Double humidite) {
        this.humidite = humidite;
    }

    public Double getVitesseVent() {
        return vitesseVent;
    }

    public void setVitesseVent(Double vitesseVent) {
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