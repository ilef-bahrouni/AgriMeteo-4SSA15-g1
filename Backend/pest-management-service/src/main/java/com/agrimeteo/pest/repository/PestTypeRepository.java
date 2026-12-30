package com.agrimeteo.pest.repository;

import com.agrimeteo.pest.domain.PestType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PestTypeRepository extends JpaRepository<PestType, Long> {

    boolean existsByNameIgnoreCase(String name);
}
