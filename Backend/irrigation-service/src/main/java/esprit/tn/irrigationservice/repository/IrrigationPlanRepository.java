package esprit.tn.irrigationservice.repository;

import java.util.List;

import esprit.tn.irrigationservice.Domain.IrrigationPlan;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IrrigationPlanRepository extends JpaRepository<IrrigationPlan, Long> {

    List<IrrigationPlan> findByUserId(String userId);

    boolean existsByRecommendationId(Long recommendationId);
}
