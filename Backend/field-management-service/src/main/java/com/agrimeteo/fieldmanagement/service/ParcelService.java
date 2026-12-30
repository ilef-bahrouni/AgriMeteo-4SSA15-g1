package com.agrimeteo.fieldmanagement.service;

import com.agrimeteo.fieldmanagement.dto.ParcelRequest;
import com.agrimeteo.fieldmanagement.dto.ParcelResponse;
import com.agrimeteo.fieldmanagement.exception.ResourceNotFoundException;
import com.agrimeteo.fieldmanagement.messaging.EventPublisher;
import com.agrimeteo.fieldmanagement.messaging.FieldConfigured;
import com.agrimeteo.fieldmanagement.messaging.FieldDeleted;
import com.agrimeteo.fieldmanagement.model.Parcel;
import com.agrimeteo.fieldmanagement.repository.ParcelRepository;
import com.agrimeteo.fieldmanagement.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ParcelService {

    private final ParcelRepository parcelRepository;
    private final EventPublisher eventPublisher;
    private final CurrentUser currentUser;

    public ParcelResponse createParcel(ParcelRequest request) {
        Parcel parcel = new Parcel();
        updateFields(parcel, request);
        parcel.setOwnerId(ownerFor(request, currentUser.id()));
        Instant now = Instant.now();
        parcel.setCreatedAt(now);
        parcel.setUpdatedAt(now);
        return saveAndPublish(parcel);
    }

    public List<ParcelResponse> getAllParcels() {
        return visible(currentUser.isAdmin() ? parcelRepository.findAll()
                : parcelRepository.findByOwnerId(currentUser.id()));
    }

    public ParcelResponse getParcelById(String id) {
        return toResponse(findParcel(id));
    }

    public List<ParcelResponse> getParcelsByOwner(String ownerId) {
        currentUser.checkOwner(ownerId);
        return visible(parcelRepository.findByOwnerId(ownerId));
    }

    public List<ParcelResponse> getParcelsByCropType(String cropType) {
        return visible(parcelRepository.findByCropTypeIgnoreCase(cropType));
    }

    public List<ParcelResponse> searchParcels(String name) {
        return visible(parcelRepository.findByNameContainingIgnoreCase(name));
    }

    public ParcelResponse updateParcel(String id, ParcelRequest request) {
        Parcel parcel = findParcel(id);
        updateFields(parcel, request);
        parcel.setOwnerId(ownerFor(request, parcel.getOwnerId()));
        parcel.setUpdatedAt(Instant.now());
        return saveAndPublish(parcel);
    }

    public void deleteParcel(String id) {
        Parcel parcel = findParcel(id);
        parcelRepository.delete(parcel);
        eventPublisher.publish("field.deleted", "FieldDeleted", new FieldDeleted(parcel.getId(), parcel.getOwnerId()));
    }

    private ParcelResponse saveAndPublish(Parcel parcel) {
        Parcel saved = parcelRepository.save(parcel);
        eventPublisher.publish("field.configured", "FieldConfigured", new FieldConfigured(
                saved.getId(), saved.getOwnerId(), saved.getName(), saved.getLocation(),
                saved.getLatitude(), saved.getLongitude(), saved.getCropType(), saved.getSurfaceHectares()));
        return toResponse(saved);
    }

    private Parcel findParcel(String id) {
        Parcel parcel = parcelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parcelle introuvable : " + id));
        currentUser.checkOwner(parcel.getOwnerId());
        return parcel;
    }

    private String ownerFor(ParcelRequest request, String defaultOwner) {
        String requested = request.getOwnerId();
        return currentUser.isAdmin() && requested != null && !requested.isBlank() ? requested.trim() : defaultOwner;
    }

    private List<ParcelResponse> visible(List<Parcel> parcels) {
        return parcels.stream()
                .filter(p -> currentUser.isAdmin() || currentUser.id().equals(p.getOwnerId()))
                .map(this::toResponse)
                .toList();
    }

    private void updateFields(Parcel parcel, ParcelRequest request) {
        parcel.setName(request.getName());
        parcel.setDescription(request.getDescription());
        parcel.setLocation(request.getLocation());
        parcel.setLatitude(request.getLatitude());
        parcel.setLongitude(request.getLongitude());
        parcel.setSurfaceHectares(request.getSurfaceHectares());
        parcel.setSoilType(request.getSoilType());
        parcel.setCropType(request.getCropType());
    }

    private ParcelResponse toResponse(Parcel parcel) {
        return new ParcelResponse(parcel.getId(), parcel.getName(), parcel.getDescription(), parcel.getLocation(),
                parcel.getLatitude(), parcel.getLongitude(), parcel.getSurfaceHectares(), parcel.getSoilType(),
                parcel.getCropType(), parcel.getOwnerId(), parcel.getCreatedAt(), parcel.getUpdatedAt());
    }
}
