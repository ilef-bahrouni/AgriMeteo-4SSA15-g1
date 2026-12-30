package esprit.tn.irrigationservice.Controllers;

import esprit.tn.irrigationservice.Domain.CropWaterRequirement;
import esprit.tn.irrigationservice.Services.CropWaterRequirementService;
import esprit.tn.irrigationservice.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/irrigation/crop-requirements")
@RequiredArgsConstructor
@Tag(name = "Besoins en eau")
public class CropWaterRequirementController {

    private final CropWaterRequirementService service;

    @GetMapping
    public List<CropWaterRequirement> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public CropWaterRequirement getById(@PathVariable("id") Long id) {
        return service.getById(id).orElseThrow(() -> new ResourceNotFoundException("Element " + id + " introuvable."));
    }

    @PreAuthorize("hasRole('admin')")
    @PostMapping
    public ResponseEntity<CropWaterRequirement> add(@Valid @RequestBody CropWaterRequirement body) {
        CropWaterRequirement created = service.add(body);
        return ResponseEntity.created(URI.create("/api/irrigation/crop-requirements/" + created.getId())).body(created);
    }

    @PreAuthorize("hasRole('admin')")
    @PutMapping("/{id}")
    public CropWaterRequirement update(@PathVariable("id") Long id, @Valid @RequestBody CropWaterRequirement body) {
        return service.update(id, body);
    }

    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
