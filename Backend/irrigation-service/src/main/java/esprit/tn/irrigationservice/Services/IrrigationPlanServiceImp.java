package esprit.tn.irrigationservice.Services;

import esprit.tn.irrigationservice.Domain.*;
import esprit.tn.irrigationservice.client.FieldClient;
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
public class IrrigationPlanServiceImp implements IrrigationPlanService {

    private final IrrigationPlanRepository repository;
    private final CurrentUser currentUser;
    private final FieldClient fieldClient;
    private final IIrrigationRecommendationRepository recommendations;

    @Override
    public IrrigationPlan add(IrrigationPlan entity) {
        entity.setId(null);
        prepare(entity);
        return repository.save(entity);
    }

    @Override
    public List<IrrigationPlan> getAll() {
        return currentUser.isAdmin() ? repository.findAll() : repository.findByUserId(currentUser.id());
    }

    @Override
    public Optional<IrrigationPlan> getById(Long id) {
        Optional<IrrigationPlan> found = repository.findById(id);
        found.ifPresent(p -> currentUser.checkOwner(p.getUserId()));
        return found;
    }

    @Override
    public IrrigationPlan update(Long id, IrrigationPlan entity) {
        find(id);
        entity.setId(id);
        prepare(entity);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        repository.delete(find(id));
    }

    private IrrigationPlan find(Long id) {
        return getById(id).orElseThrow(() -> new ResourceNotFoundException("Plan " + id + " introuvable."));
    }

    private void prepare(IrrigationPlan entity) {
        if (entity.getEndDate().isBefore(entity.getStartDate())) {
            throw new IllegalArgumentException("La date de fin doit suivre la date de debut.");
        }
        entity.setUserId(fieldClient.findById(entity.getFieldId()).ownerId());
        if (entity.getStatus() == null) {
            entity.setStatus(IrrigationStatus.PLANNED);
        }
        if (entity.getRecommendationId() != null) {
            IrrigationRecommendation recommendation = recommendations.findById(entity.getRecommendationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Recommandation introuvable."));
            currentUser.checkOwner(recommendation.getUserId());
            recommendation.setStatus(RecommendationStatus.ACCEPTED);
            entity.setRecommendation(recommendation);
        }
    }
}
