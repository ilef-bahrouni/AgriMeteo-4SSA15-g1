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
public class IrrigationRuleServiceImp implements IrrigationRuleService {

    private final IrrigationRuleRepository repository;

    @Override
    public IrrigationRule add(IrrigationRule entity) {
        entity.setId(null);
        prepare(entity);
        return repository.save(entity);
    }

    @Override
    public List<IrrigationRule> getAll() {
        return repository.findAll();
    }

    @Override
    public Optional<IrrigationRule> getById(Long id) {
        Optional<IrrigationRule> found = repository.findById(id);
        return found;
    }

    @Override
    public IrrigationRule update(Long id, IrrigationRule entity) {
        find(id);
        entity.setId(id);
        prepare(entity);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        repository.delete(find(id));
    }

    private IrrigationRule find(Long id) {
        return getById(id).orElseThrow(() -> new ResourceNotFoundException("Regle " + id + " introuvable."));
    }

    private void prepare(IrrigationRule entity) {
        if (entity.getActive() == null) {
            entity.setActive(true);
        }
    }
}
