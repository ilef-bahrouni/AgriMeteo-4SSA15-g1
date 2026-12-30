package com.agrimeteo.pest.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Ravageur ou maladie, avec les conditions meteo favorables a son developpement. */
@Entity
@Table(name = "pest_types")
@Getter
@Setter
@NoArgsConstructor
public class PestType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Size(max = 500)
    private String description;

    @NotNull
    private Double minTemperature;

    @NotNull
    private Double maxTemperature;

    @NotNull
    @Min(0)
    @Max(100)
    private Double minHumidity;

    @Size(max = 300)
    private String recommendedTreatment;
}
