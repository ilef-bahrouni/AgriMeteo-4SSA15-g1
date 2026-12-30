package com.agrimeteo.pest.repository;

import com.agrimeteo.pest.domain.PestObservation;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PestObservationRepository extends JpaRepository<PestObservation, Long> {

    List<PestObservation> findByUserId(String userId);

    boolean existsByFieldIdAndPestTypeIdAndObservedAtGreaterThanEqual(String fieldId, Long pestTypeId, LocalDate since);

    boolean existsByPestTypeId(Long pestTypeId);
}
