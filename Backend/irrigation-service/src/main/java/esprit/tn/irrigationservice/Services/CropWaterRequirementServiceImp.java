package esprit.tn.irrigationservice.Services;

import esprit.tn.irrigationservice.Domain.*;
import esprit.tn.irrigationservice.exception.ResourceNotFoundException;
import esprit.tn.irrigationservice.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class CropWaterRequirementServiceImp implements CropWaterRequirementService {

    private final ICropWaterRequirementRepository repository;

    @Override
    public CropWaterRequirement add(CropWaterRequirement entity) {
        entity.setId(null);
        prepare(entity);
        return repository.save(entity);
    }

    @Override
    public List<CropWaterRequirement> getAll() {
        return repository.findAll();
    }

    @Override
    public Optional<CropWaterRequirement> getById(Long id) {
        Optional<CropWaterRequirement> found = repository.findById(id);
        return found;
    }

    @Override
    public CropWaterRequirement update(Long id, CropWaterRequirement entity) {
        find(id);
        entity.setId(id);
        prepare(entity);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        repository.delete(find(id));
    }

    private CropWaterRequirement find(Long id) {
        return getById(id).orElseThrow(() -> new ResourceNotFoundException("Besoin en eau " + id + " introuvable."));
    }

    private void prepare(CropWaterRequirement entity) {
        // aucune regle supplementaire : la validation est faite par Bean Validation
    }
}
