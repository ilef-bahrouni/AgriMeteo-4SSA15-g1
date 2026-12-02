package com.agrimeteo.sensorservice.dto;

import com.agrimeteo.sensorservice.domain.SensorStatus;
import com.agrimeteo.sensorservice.domain.SensorType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "Donnees pour creer ou modifier un capteur")
public record SensorRequest(
        @Schema(example = "HUM-P1-02") @NotBlank @Size(max = 50) String code,
        @Schema(example = "HUMIDITE_SOL") @NotNull SensorType type,
        @Schema(example = "1") @NotNull @Positive Long fieldId,
        @Schema(description = "ACTIF par defaut si absent") SensorStatus status,
        @Schema(description = "Date du jour si absente") LocalDate installedAt
) {
}
