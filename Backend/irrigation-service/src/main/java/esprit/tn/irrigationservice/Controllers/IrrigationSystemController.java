package esprit.tn.irrigationservice.Controllers;

import esprit.tn.irrigationservice.Domain.IrrigationSystem;
import esprit.tn.irrigationservice.Services.IrrigationSystemService;
import esprit.tn.irrigationservice.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/irrigation/systems")
@RequiredArgsConstructor
@Tag(name = "Systemes")
public class IrrigationSystemController {

    private final IrrigationSystemService service;

    @GetMapping
    public List<IrrigationSystem> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public IrrigationSystem getById(@PathVariable("id") Long id) {
        return service.getById(id).orElseThrow(() -> new ResourceNotFoundException("Element " + id + " introuvable."));
    }

    @PostMapping
    public ResponseEntity<IrrigationSystem> add(@Valid @RequestBody IrrigationSystem body) {
        IrrigationSystem created = service.add(body);
        return ResponseEntity.created(URI.create("/api/irrigation/systems/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    public IrrigationSystem update(@PathVariable("id") Long id, @Valid @RequestBody IrrigationSystem body) {
        return service.update(id, body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
