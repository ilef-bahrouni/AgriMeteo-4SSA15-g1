package esprit.tn.irrigationservice.Controllers;

import esprit.tn.irrigationservice.Domain.IrrigationPlan;
import esprit.tn.irrigationservice.Services.IrrigationPlanService;
import esprit.tn.irrigationservice.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/irrigation/plans")
@RequiredArgsConstructor
@Tag(name = "Plans")
public class IrrigationPlanController {

    private final IrrigationPlanService service;

    @GetMapping
    public List<IrrigationPlan> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public IrrigationPlan getById(@PathVariable("id") Long id) {
        return service.getById(id).orElseThrow(() -> new ResourceNotFoundException("Element " + id + " introuvable."));
    }

    @PostMapping
    public ResponseEntity<IrrigationPlan> add(@Valid @RequestBody IrrigationPlan body) {
        IrrigationPlan created = service.add(body);
        return ResponseEntity.created(URI.create("/api/irrigation/plans/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    public IrrigationPlan update(@PathVariable("id") Long id, @Valid @RequestBody IrrigationPlan body) {
        return service.update(id, body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
