package com.fsa.membership_engine.repository;

import com.fsa.membership_engine.entity.Feature;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FeatureRepository extends JpaRepository<Feature,Long> {
    Optional<Feature> findByName(String name);
}
