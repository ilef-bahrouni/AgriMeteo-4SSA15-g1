package com.agrimeteo.pest.repository;

import com.agrimeteo.pest.domain.Treatment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TreatmentRepository extends JpaRepository<Treatment, Long> {

    List<Treatment> findByUserId(String userId);

    List<Treatment> findByFieldIdAndStatusNot(String fieldId, com.agrimeteo.pest.domain.TreatmentStatus status);
}
