package com.agrimeteo.pest.web;

import com.agrimeteo.pest.domain.*;
import com.agrimeteo.pest.service.PestCatalogService;
import com.agrimeteo.pest.service.RiskAssessmentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/pests")
@RequiredArgsConstructor
@Tag(name = "Ravageurs", description = "Ravageurs, observations, traitements et risques")
public class PestController {

    private final PestCatalogService service;
    private final RiskAssessmentService assessments;

    @GetMapping("/risks")
    public List<RiskAssessment> risks() {
        return assessments.findAll();
    }

    @GetMapping("/types")
    public List<PestType> types() {
        return service.types();
    }

    @GetMapping("/types/{id}")
    public PestType type(@PathVariable("id") Long id) {
        return service.type(id);
    }

    @PreAuthorize("hasRole('admin')")
    @PostMapping("/types")
    public ResponseEntity<PestType> createPestType(@Valid @RequestBody PestType body) {
        PestType created = service.createType(body);
        return ResponseEntity.created(URI.create("/api/pests/types/" + created.getId())).body(created);
    }

    @PreAuthorize("hasRole('admin')")
    @PutMapping("/types/{id}")
    public PestType updatePestType(@PathVariable("id") Long id, @Valid @RequestBody PestType body) {
        return service.updateType(id, body);
    }

    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/types/{id}")
    public ResponseEntity<Void> deletePestType(@PathVariable("id") Long id) {
        service.deleteType(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/observations")
    public List<PestObservation> observations() {
        return service.observations();
    }

    @GetMapping("/observations/{id}")
    public PestObservation observation(@PathVariable("id") Long id) {
        return service.observation(id);
    }

    @PostMapping("/observations")
    public ResponseEntity<PestObservation> createPestObservation(@Valid @RequestBody PestObservation body) {
        PestObservation created = service.saveObservation(null, body);
        return ResponseEntity.created(URI.create("/api/pests/observations/" + created.getId())).body(created);
    }

    @PutMapping("/observations/{id}")
    public PestObservation updatePestObservation(@PathVariable("id") Long id, @Valid @RequestBody PestObservation body) {
        return service.saveObservation(id, body);
    }

    @DeleteMapping("/observations/{id}")
    public ResponseEntity<Void> deletePestObservation(@PathVariable("id") Long id) {
        service.deleteObservation(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/treatments")
    public List<Treatment> treatments() {
        return service.treatments();
    }

    @GetMapping("/treatments/{id}")
    public Treatment treatment(@PathVariable("id") Long id) {
        return service.treatment(id);
    }

    @PostMapping("/treatments")
    public ResponseEntity<Treatment> createTreatment(@Valid @RequestBody Treatment body) {
        Treatment created = service.saveTreatment(null, body);
        return ResponseEntity.created(URI.create("/api/pests/treatments/" + created.getId())).body(created);
    }

    @PutMapping("/treatments/{id}")
    public Treatment updateTreatment(@PathVariable("id") Long id, @Valid @RequestBody Treatment body) {
        return service.saveTreatment(id, body);
    }

    @DeleteMapping("/treatments/{id}")
    public ResponseEntity<Void> deleteTreatment(@PathVariable("id") Long id) {
        service.deleteTreatment(id);
        return ResponseEntity.noContent().build();
    }
}
