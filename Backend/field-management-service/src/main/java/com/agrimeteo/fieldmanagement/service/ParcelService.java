package com.agrimeteo.fieldmanagement.service;

import com.agrimeteo.fieldmanagement.dto.ParcelRequest;
import com.agrimeteo.fieldmanagement.dto.ParcelResponse;
import com.agrimeteo.fieldmanagement.exception.ParcelNotFoundException;
import com.agrimeteo.fieldmanagement.model.Parcel;
import com.agrimeteo.fieldmanagement.repository.ParcelRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ParcelService {

    private final ParcelRepository parcelRepository;

    // CREATE
    public ParcelResponse createParcel(ParcelRequest request) {

        Parcel parcel = new Parcel();

        updateFields(parcel, request);

        Instant now = Instant.now();
        parcel.setCreatedAt(now);
        parcel.setUpdatedAt(now);

        return toResponse(parcelRepository.save(parcel));
    }

    // READ ALL
    public List<ParcelResponse> getAllParcels() {

        return parcelRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // READ BY ID
    public ParcelResponse getParcelById(String id) {

        return toResponse(findParcel(id));
    }

    // READ BY OWNER
    public List<ParcelResponse> getParcelsByOwner(String ownerId) {

        return parcelRepository.findByOwnerId(ownerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // READ BY CROP TYPE
    public List<ParcelResponse> getParcelsByCropType(String cropType) {

        return parcelRepository.findByCropTypeIgnoreCase(cropType)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // SEARCH BY NAME
    public List<ParcelResponse> searchParcels(String name) {

        return parcelRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // UPDATE
    public ParcelResponse updateParcel(
            String id, ParcelRequest request) {

        Parcel parcel = findParcel(id);

        updateFields(parcel, request);
        parcel.setUpdatedAt(Instant.now());

        return toResponse(parcelRepository.save(parcel));
    }

    // DELETE
    public void deleteParcel(String id) {

        Parcel parcel = findParcel(id);

        parcelRepository.delete(parcel);
    }

    // FIND EXISTING PARCEL
    private Parcel findParcel(String id) {

        return parcelRepository.findById(id)
                .orElseThrow(() ->
                        new ParcelNotFoundException(id));
    }

    // MAP REQUEST TO ENTITY
    private void updateFields(
            Parcel parcel, ParcelRequest request) {

        parcel.setName(request.getName());
        parcel.setDescription(request.getDescription());
        parcel.setLocation(request.getLocation());
        parcel.setLatitude(request.getLatitude());
        parcel.setLongitude(request.getLongitude());
        parcel.setSurfaceHectares(request.getSurfaceHectares());
        parcel.setSoilType(request.getSoilType());
        parcel.setCropType(request.getCropType());
        parcel.setOwnerId(request.getOwnerId());
    }

    // MAP ENTITY TO RESPONSE
    private ParcelResponse toResponse(Parcel parcel) {

        return new ParcelResponse(
                parcel.getId(),
                parcel.getName(),
                parcel.getDescription(),
                parcel.getLocation(),
                parcel.getLatitude(),
                parcel.getLongitude(),
                parcel.getSurfaceHectares(),
                parcel.getSoilType(),
                parcel.getCropType(),
                parcel.getOwnerId(),
                parcel.getCreatedAt(),
                parcel.getUpdatedAt()
        );
    }
}