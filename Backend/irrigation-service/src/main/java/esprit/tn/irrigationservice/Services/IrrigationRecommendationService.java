package esprit.tn.irrigationservice.Services;

import esprit.tn.irrigationservice.Domain.IrrigationRecommendation;
import esprit.tn.irrigationservice.Domain.RecommendationStatus;

import java.util.List;
import java.util.Optional;

public interface IrrigationRecommendationService {

    List<IrrigationRecommendation> getAll();

    Optional<IrrigationRecommendation> getById(Long id);

    /** Calcul immediat demande par l'utilisateur (appels OpenFeign vers Field et Sensor). */
    IrrigationRecommendation generate(String fieldId);

    IrrigationRecommendation changeStatus(Long id, RecommendationStatus status);

    void delete(Long id);
}
