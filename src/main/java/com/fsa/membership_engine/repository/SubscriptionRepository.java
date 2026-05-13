package com.fsa.membership_engine.repository;

import com.fsa.membership_engine.entity.Subscription;
import com.fsa.membership_engine.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription,Long> {
    Optional<Subscription> findByUserAndStatus(Users user, String status);
}
