package com.fsa.membership_engine.service;

import com.fsa.membership_engine.entity.Subscription;
import com.fsa.membership_engine.entity.Users;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class AccessControlService {
    public boolean hasAccess(Users user, String featureName) {

        Subscription subscription = user.getSubscription();

        if (subscription == null ||
                !"ACTIVE".equals(subscription.getStatus()) ||
                subscription.getExpiryDate().isBefore(LocalDate.now())) {
            return false;
        }

        return subscription.getTier()
                .getFeatures()
                .stream()
                .anyMatch(f -> f.getName().equalsIgnoreCase(featureName));
    }
}
