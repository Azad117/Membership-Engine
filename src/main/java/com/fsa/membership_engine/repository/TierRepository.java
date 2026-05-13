package com.fsa.membership_engine.repository;

import com.fsa.membership_engine.entity.Tier;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TierRepository extends JpaRepository<Tier,Long> {
}
