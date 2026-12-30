package com.agrimeteo.fieldmanagement.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ParcelRequest {

    @NotBlank(message = "Parcel name is required")
    @Size(max = 100)
    private String name;

    @Size(max = 500)
    private String description;

    @NotBlank(message = "Location is required")
    private String location;

    @NotNull(message = "Latitude is required")
    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    private Double longitude;

    @NotNull(message = "Surface area is required")
    @Positive(message = "Surface area must be positive")
    private Double surfaceHectares;

    @NotBlank(message = "Soil type is required")
    private String soilType;

    @NotBlank(message = "Crop type is required")
    private String cropType;

    // Utilisateur connecte par defaut ; seul un admin peut choisir un autre proprietaire
    private String ownerId;
}