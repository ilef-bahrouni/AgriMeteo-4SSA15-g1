package com.agrimeteo.sensorservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.Instant;

@Schema(description = "Mesure envoyee par un capteur")
public record MeasurementRequest(
        @Schema(example = "27.5") @NotNull Double value,
        @Schema(description = "Instant de la mesure ; maintenant si absent. Ne peut pas etre dans le futur.")
        @PastOrPresent Instant measuredAt
) {
}
