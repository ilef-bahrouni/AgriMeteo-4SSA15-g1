package com.agrimeteo.weather.repository;

import com.agrimeteo.weather.model.Weather;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface WeatherRepository extends CrudRepository<Weather, Long> {

    Optional<Weather> findFirstByLocalisationIgnoreCaseAndDateHeureLessThanEqualOrderByDateHeureDescIdDesc(
            String localisation, LocalDateTime maintenant);

    List<Weather> findByLocalisationIgnoreCaseAndDateHeureLessThanEqualOrderByDateHeureDescIdDesc(
            String localisation, LocalDateTime maintenant);

    List<Weather> findByFieldIdOrderByDateHeureDescIdDesc(String fieldId);
}