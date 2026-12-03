package com.agrimeteo.fieldmanagement.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "parcels")
public class Parcel {

    @Id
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