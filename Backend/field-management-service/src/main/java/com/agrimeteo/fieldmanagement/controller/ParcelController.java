package com.agrimeteo.fieldmanagement.controller;

import com.agrimeteo.fieldmanagement.dto.ParcelRequest;
import com.agrimeteo.fieldmanagement.dto.ParcelResponse;
import com.agrimeteo.fieldmanagement.service.ParcelService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/parcels")
@RequiredArgsConstructor
public class ParcelController {

    private final ParcelService parcelService;

    // CREATE PARCEL
    @PostMapping
    public ResponseEntity<ParcelResponse> createParcel(
            @Valid @RequestBody ParcelRequest request) {

        ParcelResponse response =
                parcelService.createParcel(request);

        return ResponseEntity
                .created(URI.create("/api/parcels/" + response.getId()))
                .body(response);
    }

    // GET ALL PARCELS
    @GetMapping
    public ResponseEntity<List<ParcelResponse>> getAllParcels() {

        return ResponseEntity.ok(
                parcelService.getAllParcels());
    }

    // GET PARCEL BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ParcelResponse> getParcelById(
            @PathVariable("id") String id) {

        return ResponseEntity.ok(
                parcelService.getParcelById(id));
    }

    // GET PARCELS BY OWNER
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<ParcelResponse>> getParcelsByOwner(
            @PathVariable("ownerId") String ownerId) {

        return ResponseEntity.ok(
                parcelService.getParcelsByOwner(ownerId));
    }

    // GET PARCELS BY CROP TYPE
    @GetMapping("/crop/{cropType}")
    public ResponseEntity<List<ParcelResponse>> getParcelsByCropType(
            @PathVariable("cropType") String cropType) {

        return ResponseEntity.ok(
                parcelService.getParcelsByCropType(cropType));
    }

    // SEARCH PARCELS BY NAME
    @GetMapping("/search")
    public ResponseEntity<List<ParcelResponse>> searchParcels(
            @RequestParam("name") String name) {

        return ResponseEntity.ok(
                parcelService.searchParcels(name));
    }

    // UPDATE PARCEL
    @PutMapping("/{id}")
    public ResponseEntity<ParcelResponse> updateParcel(
            @PathVariable("id") String id,
            @Valid @RequestBody ParcelRequest request) {

        return ResponseEntity.ok(
                parcelService.updateParcel(id, request));
    }

    // DELETE PARCEL
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteParcel(
            @PathVariable("id") String id) {

        parcelService.deleteParcel(id);

        return ResponseEntity.noContent().build();
    }
}