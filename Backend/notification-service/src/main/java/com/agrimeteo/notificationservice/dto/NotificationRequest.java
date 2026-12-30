package com.agrimeteo.notificationservice.dto;

import com.agrimeteo.notificationservice.domain.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NotificationRequest(@NotBlank String userId, @NotBlank @Size(max = 150) String title,
                                  @NotBlank @Size(max = 1000) String message, @NotNull NotificationType type) {
}
