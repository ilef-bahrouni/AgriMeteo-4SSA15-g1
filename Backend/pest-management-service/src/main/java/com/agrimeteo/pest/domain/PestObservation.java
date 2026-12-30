package com.agrimeteo.pest.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

/** Observation faite par un agriculteur sur une parcelle. */
@Entity
@Table(name = "pest_observations")
@Getter
@Setter
@NoArgsConstructor
public class PestObservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String fieldId;

    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY)
    @Column(nullable = false)
    private String userId;

    @NotNull
    private Long pestTypeId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private RiskLevel severity;

    @Size(max = 500)
    private String notes;

    @PastOrPresent
    private LocalDate observedAt;
}
