package esprit.tn.irrigationservice.Services;

import esprit.tn.irrigationservice.Domain.*;
import esprit.tn.irrigationservice.exception.ResourceNotFoundException;
import esprit.tn.irrigationservice.repository.*;
import esprit.tn.irrigationservice.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class IrrigationRecordServiceImp implements IrrigationRecordService {

    private final IrrigationRecordRepository repository;
    private final CurrentUser currentUser;
    private final IrrigationPlanRepository plans;

    @Override
    public IrrigationRecord add(IrrigationRecord entity) {
        entity.setId(null);
        prepare(entity);
        return repository.save(entity);
    }

    @Override
    public List<IrrigationRecord> getAll() {
        return currentUser.isAdmin() ? repository.findAll() : repository.findByIrrigationPlanUserId(currentUser.id());
    }

    @Override
    public Optional<IrrigationRecord> getById(Long id) {
        Optional<IrrigationRecord> found = repository.findById(id);
        found.ifPresent(r -> currentUser.checkOwner(r.getIrrigationPlan().getUserId()));
        return found;
    }

    @Override
    public IrrigationRecord update(Long id, IrrigationRecord entity) {
        find(id);
        entity.setId(id);
        prepare(entity);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        repository.delete(find(id));
    }

    private IrrigationRecord find(Long id) {
        return getById(id).orElseThrow(() -> new ResourceNotFoundException("Releve " + id + " introuvable."));
    }

    private void prepare(IrrigationRecord entity) {
        IrrigationPlan plan = plans.findById(entity.getIrrigationPlanId())
                .orElseThrow(() -> new ResourceNotFoundException("Plan d'irrigation introuvable."));
        currentUser.checkOwner(plan.getUserId());
        entity.setIrrigationPlan(plan);
        if (entity.getStatus() == null) {
            entity.setStatus(IrrigationStatus.COMPLETED);
        }
    }
}
