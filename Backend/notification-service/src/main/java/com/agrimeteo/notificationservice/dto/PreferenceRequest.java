package com.agrimeteo.notificationservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record PreferenceRequest(@NotNull Boolean weatherAlerts, @NotNull Boolean irrigationAlerts,
                                @NotNull Boolean pestAlerts, @NotNull Boolean sensorAlerts,
                                @Pattern(regexp = "IN_APP", message = "seul le canal IN_APP est disponible") String channel) {
}
