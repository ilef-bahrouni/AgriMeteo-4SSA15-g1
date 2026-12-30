package com.agrimeteo.pest.repository;

import com.agrimeteo.pest.domain.RiskAssessment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RiskAssessmentRepository extends JpaRepository<RiskAssessment, Long> {

    List<RiskAssessment> findByUserIdOrderByAssessedAtDesc(String userId);

    List<RiskAssessment> findAllByOrderByAssessedAtDesc();
}
