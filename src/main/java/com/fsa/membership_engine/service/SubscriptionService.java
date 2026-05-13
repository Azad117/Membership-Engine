package com.fsa.membership_engine.service;

import com.fsa.membership_engine.dto.SubscriptionStatusDTO;
import com.fsa.membership_engine.entity.Subscription;
import com.fsa.membership_engine.entity.Tier;
import com.fsa.membership_engine.entity.Users;
import com.fsa.membership_engine.exception.ResourceNotFoundException;
import com.fsa.membership_engine.repository.SubscriptionRepository;
import com.fsa.membership_engine.repository.TierRepository;
import com.fsa.membership_engine.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final UserRepository userRepository;
    private final TierRepository tierRepository;
    private final SubscriptionRepository subscriptionRepository;

    @Transactional
    public void upgradeSubscription(String email, String tierName) {
        Users user = userRepository.findByEmail(email);
        if (user == null) {
            throw new ResourceNotFoundException("User not found: " + email);
        }

        Tier newTier = tierRepository.findAll()
                .stream()
                .filter(t -> t.getName().equalsIgnoreCase(tierName))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Tier not found for name: " + tierName));

        Subscription subscription = user.getSubscription();

        // Smarter Upgrade Logic
        if (subscription.getTier() != null && subscription.getTier().getName().equalsIgnoreCase(newTier.getName())) {
            // Extending current exact plan
            LocalDate currentExpiry = subscription.getExpiryDate();
            if (currentExpiry == null || currentExpiry.isBefore(LocalDate.now())) {
                subscription.setExpiryDate(LocalDate.now().plusDays(newTier.getDurationDays()));
            } else {
                subscription.setExpiryDate(currentExpiry.plusDays(newTier.getDurationDays()));
            }
        } else {
            // Changing to a brand new plan
            subscription.setTier(newTier);
            subscription.setExpiryDate(LocalDate.now().plusDays(newTier.getDurationDays()));
        }

        subscriptionRepository.save(subscription);
    }

    @Transactional
    public void downgradeSubscription(String email, String tierName) {
        Users user = userRepository.findByEmail(email);
        if (user == null) {
            throw new ResourceNotFoundException("User not found: " + email);
        }

        Tier newTier = tierRepository.findAll()
                .stream()
                .filter(t -> t.getName().equalsIgnoreCase(tierName))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Tier not found for name: " + tierName));

        Subscription subscription = user.getSubscription();
        if (subscription == null) {
            throw new ResourceNotFoundException("No active subscription found to downgrade.");
        }

        subscription.setTier(newTier);
        if (newTier.getDurationDays() > 0) {
            subscription.setExpiryDate(LocalDate.now().plusDays(newTier.getDurationDays()));
        } else {
            subscription.setExpiryDate(LocalDate.now().plusDays(3650)); // Default fallback for free
        }
        
        subscriptionRepository.save(subscription);
    }

    public SubscriptionStatusDTO getSubscriptionStatus(String email) {
        Users user = userRepository.findByEmail(email);
        if (user == null) {
            throw new ResourceNotFoundException("User not found: " + email);
        }

        Subscription subscription = user.getSubscription();

        if (subscription == null || subscription.getTier() == null) {
            return SubscriptionStatusDTO.builder()
                    .tier("None")
                    .status("None")
                    .expiryDate("N/A")
                    .daysRemaining(0L)
                    .build();
        }

        long daysRemaining = 0;
        if (subscription.getExpiryDate() != null) {
            daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), subscription.getExpiryDate());
            if (daysRemaining < 0)
                daysRemaining = 0;
        }

        return SubscriptionStatusDTO.builder()
                .tier(subscription.getTier().getName())
                .status(subscription.getStatus())
                .expiryDate(subscription.getExpiryDate() != null ? subscription.getExpiryDate().toString() : "N/A")
                .daysRemaining(daysRemaining)
                .build();
    }
}
