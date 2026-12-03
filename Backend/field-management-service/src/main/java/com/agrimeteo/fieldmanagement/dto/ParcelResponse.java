package com.agrimeteo.fieldmanagement.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParcelResponse {

    private String id;
    private String name;
    private String description;
    private String location;
    private Double latitude;
    private Double longitude;
    private Double surfaceHectares;
    private String soilType;
    private String cropType;
    private String ownerId;
    private Instant createdAt;
    private Instant updatedAt;
}