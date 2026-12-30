package com.agrimeteo.pest.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

/** Traitement d une parcelle. L irrigation est suspendue pendant waitingHours apres la pulverisation. */
@Entity
@Table(name = "treatments")
@Getter
@Setter
@NoArgsConstructor
public class Treatment {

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

    @NotBlank
    @Size(max = 150)
    private String product;

    @NotNull
    private LocalDateTime sprayDate;

    @NotNull
    @Min(0)
    @Max(720)
    private Integer waitingHours;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private TreatmentStatus status = TreatmentStatus.PLANNED;
}
