package esprit.tn.irrigationservice.repository;

import java.util.List;

import esprit.tn.irrigationservice.Domain.IrrigationRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IIrrigationRecommendationRepository  extends JpaRepository<IrrigationRecommendation, Long> {

    List<IrrigationRecommendation> findByUserIdOrderByRecommendationDateDesc(String userId);

    List<IrrigationRecommendation> findAllByOrderByRecommendationDateDesc();
}
