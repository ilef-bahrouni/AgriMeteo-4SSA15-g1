package esprit.tn.irrigationservice.Controllers;

import esprit.tn.irrigationservice.Domain.IrrigationRule;
import esprit.tn.irrigationservice.Services.IrrigationRuleService;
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
@RequestMapping("/api/irrigation/rules")
@RequiredArgsConstructor
@Tag(name = "Regles")
public class IrrigationRuleController {

    private final IrrigationRuleService service;

    @GetMapping
    public List<IrrigationRule> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public IrrigationRule getById(@PathVariable("id") Long id) {
        return service.getById(id).orElseThrow(() -> new ResourceNotFoundException("Element " + id + " introuvable."));
    }

    @PreAuthorize("hasRole('admin')")
    @PostMapping
    public ResponseEntity<IrrigationRule> add(@Valid @RequestBody IrrigationRule body) {
        IrrigationRule created = service.add(body);
        return ResponseEntity.created(URI.create("/api/irrigation/rules/" + created.getId())).body(created);
    }

    @PreAuthorize("hasRole('admin')")
    @PutMapping("/{id}")
    public IrrigationRule update(@PathVariable("id") Long id, @Valid @RequestBody IrrigationRule body) {
        return service.update(id, body);
    }

    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
