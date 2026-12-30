package com.agrimeteo.sensorservice.web;

import com.agrimeteo.sensorservice.dto.FieldConditionsResponse;
import com.agrimeteo.sensorservice.dto.MeasurementResponse;
import com.agrimeteo.sensorservice.service.MeasurementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/measurements")
@Tag(name = "Mesures", description = "Mesures des capteurs, par parcelle")
public class MeasurementController {

    private final MeasurementService measurementService;

    public MeasurementController(MeasurementService measurementService) {
        this.measurementService = measurementService;
    }

    @Operation(summary = "Dernieres conditions du sol d'une parcelle (utilise par Irrigation Service)")
    @ApiResponse(responseCode = "200", description = "Humidite et temperature du sol les plus recentes")
    @ApiResponse(responseCode = "404", description = "Aucun capteur actif sur la parcelle")
    @GetMapping("/latest/{fieldId}")
    public FieldConditionsResponse latest(@PathVariable("fieldId") String fieldId) {
        return measurementService.latestForField(fieldId);
    }

    @Operation(summary = "Historique des mesures d'une parcelle (24 dernieres heures par defaut)")
    @ApiResponse(responseCode = "200", description = "Mesures triees par date croissante")
    @ApiResponse(responseCode = "400", description = "Intervalle de dates invalide")
    @GetMapping("/history")
    public List<MeasurementResponse> history(
            @RequestParam("fieldId") String fieldId,
            @RequestParam(name = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(name = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return measurementService.historyByField(fieldId, from, to);
    }

    @Operation(summary = "Recuperer une mesure par son id")
    @ApiResponse(responseCode = "200", description = "Mesure trouvee")
    @ApiResponse(responseCode = "404", description = "Mesure introuvable")
    @GetMapping("/{id}")
    public MeasurementResponse get(@PathVariable("id") Long id) {
        return measurementService.findById(id);
    }
}
