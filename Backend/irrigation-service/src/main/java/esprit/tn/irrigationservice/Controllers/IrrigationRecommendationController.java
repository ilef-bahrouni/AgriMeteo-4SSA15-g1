package esprit.tn.irrigationservice.Controllers;

import esprit.tn.irrigationservice.Domain.IrrigationRecommendation;
import esprit.tn.irrigationservice.Domain.RecommendationStatus;
import esprit.tn.irrigationservice.Services.IrrigationRecommendationService;
import esprit.tn.irrigationservice.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Les recommandations sont calculees par le service : pas de creation manuelle libre. */
@RestController
@RequestMapping("/api/irrigation/recommendations")
@RequiredArgsConstructor
@Tag(name = "Recommandations")
public class IrrigationRecommendationController {

    private final IrrigationRecommendationService service;

    @GetMapping
    public List<IrrigationRecommendation> getAll(@RequestParam(name = "fieldId", required = false) String fieldId) {
        return service.getAll().stream().filter(r -> fieldId == null || fieldId.equals(r.getFieldId())).toList();
    }

    @GetMapping("/{id}")
    public IrrigationRecommendation getById(@PathVariable("id") Long id) {
        return service.getById(id).orElseThrow(() -> new ResourceNotFoundException("Recommandation introuvable."));
    }

    @Operation(summary = "Calculer maintenant (OpenFeign vers Field Management et Sensor)")
    @PostMapping("/generate/{fieldId}")
    public ResponseEntity<IrrigationRecommendation> generate(@PathVariable("fieldId") String fieldId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.generate(fieldId));
    }

    @PatchMapping("/{id}/status")
    public IrrigationRecommendation changeStatus(@PathVariable("id") Long id,
                                                 @RequestParam("status") RecommendationStatus status) {
        return service.changeStatus(id, status);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
