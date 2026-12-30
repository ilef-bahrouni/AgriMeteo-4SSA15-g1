package esprit.tn.irrigationservice.Services;

import esprit.tn.irrigationservice.Domain.*;
import esprit.tn.irrigationservice.client.FieldClient;
import esprit.tn.irrigationservice.client.ParcelDto;
import esprit.tn.irrigationservice.client.SensorClient;
import esprit.tn.irrigationservice.exception.ConflictException;
import esprit.tn.irrigationservice.exception.ResourceNotFoundException;
import esprit.tn.irrigationservice.repository.*;
import esprit.tn.irrigationservice.security.CurrentUser;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class IrrigationRecommendationServiceImp implements IrrigationRecommendationService {

    private final IIrrigationRecommendationRepository repository;
    private final IrrigationPlanRepository plans;
    private final FieldContextRepository contexts;
    private final RecommendationEngine engine;
    private final FieldClient fieldClient;
    private final SensorClient sensorClient;
    private final CurrentUser currentUser;

    @Override
    public List<IrrigationRecommendation> getAll() {
        return currentUser.isAdmin() ? repository.findAllByOrderByRecommendationDateDesc()
                : repository.findByUserIdOrderByRecommendationDateDesc(currentUser.id());
    }

    @Override
    public Optional<IrrigationRecommendation> getById(Long id) {
        Optional<IrrigationRecommendation> found = repository.findById(id);
        found.ifPresent(r -> currentUser.checkOwner(r.getUserId()));
        return found;
    }

    @Override
    public IrrigationRecommendation generate(String fieldId) {
        ParcelDto parcel = fieldClient.findById(fieldId);
        FieldContext context = contexts.findById(fieldId).orElseGet(FieldContext::new);
        context.setFieldId(fieldId);
        context.setUserId(parcel.ownerId());
        context.setFieldName(parcel.name());
        context.setCropType(parcel.cropType());
        try {
            Double moisture = sensorClient.latest(fieldId).soilMoisture();
            if (moisture != null) {
                context.setSoilMoisture(moisture);
            }
        } catch (FeignException.NotFound e) {
            context.setSoilMoisture(null); // pas de capteur actif : calcul sans l'humidite du sol
        }
        return engine.recommend(contexts.save(context), "MANUEL", List.of());
    }

    @Override
    public IrrigationRecommendation changeStatus(Long id, RecommendationStatus status) {
        IrrigationRecommendation recommendation = find(id);
        recommendation.setStatus(status);
        return recommendation;
    }

    @Override
    public void delete(Long id) {
        if (plans.existsByRecommendationId(id)) {
            throw new ConflictException("Cette recommandation est liee a un plan d'irrigation.");
        }
        repository.delete(find(id));
    }

    private IrrigationRecommendation find(Long id) {
        return getById(id).orElseThrow(() -> new ResourceNotFoundException("Recommandation " + id + " introuvable."));
    }
}
