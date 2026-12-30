package com.agrimeteo.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** username et active ne sont pris en compte que pour un administrateur. */
public record UserProfileRequest(
        @Size(max = 100) String username,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(max = 150) String fullName,
        @Pattern(regexp = "^$|^[+0-9 ]{8,20}$", message = "numero de telephone invalide") String phone,
        @Size(max = 100) String region,
        Boolean active) {
}
