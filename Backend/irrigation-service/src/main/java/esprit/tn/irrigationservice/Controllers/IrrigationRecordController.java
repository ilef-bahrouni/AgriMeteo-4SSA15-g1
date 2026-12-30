package esprit.tn.irrigationservice.Controllers;

import esprit.tn.irrigationservice.Domain.IrrigationRecord;
import esprit.tn.irrigationservice.Services.IrrigationRecordService;
import esprit.tn.irrigationservice.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/irrigation/records")
@RequiredArgsConstructor
@Tag(name = "Releves")
public class IrrigationRecordController {

    private final IrrigationRecordService service;

    @GetMapping
    public List<IrrigationRecord> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public IrrigationRecord getById(@PathVariable("id") Long id) {
        return service.getById(id).orElseThrow(() -> new ResourceNotFoundException("Element " + id + " introuvable."));
    }

    @PostMapping
    public ResponseEntity<IrrigationRecord> add(@Valid @RequestBody IrrigationRecord body) {
        IrrigationRecord created = service.add(body);
        return ResponseEntity.created(URI.create("/api/irrigation/records/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    public IrrigationRecord update(@PathVariable("id") Long id, @Valid @RequestBody IrrigationRecord body) {
        return service.update(id, body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
