package com.fsa.membership_engine.controller;

import com.fsa.membership_engine.dto.SubscriptionStatusDTO;
import com.fsa.membership_engine.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subscription")
@RequiredArgsConstructor
public class SubscriptionController {

        private final SubscriptionService subscriptionService;  

        @PostMapping("/upgrade/{tierName}")
        public ResponseEntity<String> upgrade(
                        @PathVariable String tierName,
                        Authentication authentication) {

                subscriptionService.upgradeSubscription(authentication.getName(), tierName);
                return ResponseEntity.ok("Upgraded Successfully");
        }

        @PostMapping("/downgrade/{tierName}")
        public ResponseEntity<String> downgrade(
                        @PathVariable String tierName,
                        Authentication authentication) {

                subscriptionService.downgradeSubscription(authentication.getName(), tierName);
                return ResponseEntity.ok("Downgraded Successfully");
        }

        @GetMapping("/status")
        public SubscriptionStatusDTO getSubscriptionStatus(Authentication authentication) {
                return subscriptionService.getSubscriptionStatus(authentication.getName());
        }
}
