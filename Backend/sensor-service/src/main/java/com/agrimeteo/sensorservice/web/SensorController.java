package com.agrimeteo.sensorservice.web;

import com.agrimeteo.sensorservice.dto.MeasurementRequest;
import com.agrimeteo.sensorservice.dto.MeasurementResponse;
import com.agrimeteo.sensorservice.dto.SensorRequest;
import com.agrimeteo.sensorservice.dto.SensorResponse;
import com.agrimeteo.sensorservice.service.MeasurementService;
import com.agrimeteo.sensorservice.service.SensorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/sensors")
@Tag(name = "Capteurs", description = "Gestion des capteurs installes sur les parcelles")
public class SensorController {

    private final SensorService sensorService;
    private final MeasurementService measurementService;

    public SensorController(SensorService sensorService, MeasurementService measurementService) {
        this.sensorService = sensorService;
        this.measurementService = measurementService;
    }

    @Operation(summary = "Lister les capteurs (filtre optionnel par parcelle)")
    @ApiResponse(responseCode = "200", description = "Liste des capteurs")
    @GetMapping
    public List<SensorResponse> list(@Parameter(description = "Id de la parcelle") @RequestParam(name = "fieldId", required = false) String fieldId) {
        return sensorService.findAll(fieldId);
    }

    @Operation(summary = "Recuperer un capteur par son id")
    @ApiResponse(responseCode = "200", description = "Capteur trouve")
    @ApiResponse(responseCode = "404", description = "Capteur introuvable")
    @GetMapping("/{id}")
    public SensorResponse get(@PathVariable("id") Long id) {
        return sensorService.findById(id);
    }

    @Operation(summary = "Creer un capteur")
    @ApiResponse(responseCode = "201", description = "Capteur cree (en-tete Location)")
    @ApiResponse(responseCode = "400", description = "Donnees invalides")
    @ApiResponse(responseCode = "409", description = "Code de capteur deja utilise")
    @PostMapping
    public ResponseEntity<SensorResponse> create(@Valid @RequestBody SensorRequest request) {
        SensorResponse created = sensorService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Modifier un capteur (remplacement complet)")
    @ApiResponse(responseCode = "200", description = "Capteur modifie")
    @ApiResponse(responseCode = "400", description = "Donnees invalides")
    @ApiResponse(responseCode = "404", description = "Capteur introuvable")
    @ApiResponse(responseCode = "409", description = "Code de capteur deja utilise")
    @PutMapping("/{id}")
    public SensorResponse update(@PathVariable("id") Long id, @Valid @RequestBody SensorRequest request) {
        return sensorService.update(id, request);
    }

    @Operation(summary = "Supprimer un capteur et ses mesures")
    @ApiResponse(responseCode = "204", description = "Capteur supprime")
    @ApiResponse(responseCode = "404", description = "Capteur introuvable")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        sensorService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ----- Sous-ressource : /api/sensors/{id}/measurements -----

    @Operation(summary = "Enregistrer une mesure pour un capteur")
    @ApiResponse(responseCode = "201", description = "Mesure enregistree (en-tete Location)")
    @ApiResponse(responseCode = "400", description = "Valeur manquante ou date dans le futur")
    @ApiResponse(responseCode = "404", description = "Capteur introuvable")
    @ApiResponse(responseCode = "409", description = "Capteur INACTIF")
    @PostMapping("/{id}/measurements")
    public ResponseEntity<MeasurementResponse> addMeasurement(@PathVariable("id") Long id,
                                                              @Valid @RequestBody MeasurementRequest request) {
        MeasurementResponse created = measurementService.record(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/measurements/{mid}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Historique des mesures d'un capteur (24 dernieres heures par defaut)")
    @ApiResponse(responseCode = "200", description = "Mesures triees par date croissante")
    @ApiResponse(responseCode = "404", description = "Capteur introuvable")
    @GetMapping("/{id}/measurements")
    public List<MeasurementResponse> history(
            @PathVariable("id") Long id,
            @Parameter(example = "2026-12-01T00:00:00Z") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(name = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return measurementService.historyBySensor(id, from, to);
    }
}
