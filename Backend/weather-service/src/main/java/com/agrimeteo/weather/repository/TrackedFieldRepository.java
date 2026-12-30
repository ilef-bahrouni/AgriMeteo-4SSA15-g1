package com.agrimeteo.weather.repository;

import com.agrimeteo.weather.model.TrackedField;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrackedFieldRepository extends JpaRepository<TrackedField, String> {

    List<TrackedField> findByUserId(String userId);
}
