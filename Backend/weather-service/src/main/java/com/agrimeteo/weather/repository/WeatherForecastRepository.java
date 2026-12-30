package com.agrimeteo.weather.repository;

import com.agrimeteo.weather.model.WeatherForecast;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface WeatherForecastRepository extends JpaRepository<WeatherForecast, Long> {

    List<WeatherForecast> findByFieldIdOrderByDate(String fieldId);

    @Modifying
    @Query("delete from WeatherForecast f where f.fieldId = :fieldId")
    void supprimerParcelle(@org.springframework.data.repository.query.Param("fieldId") String fieldId);
}
