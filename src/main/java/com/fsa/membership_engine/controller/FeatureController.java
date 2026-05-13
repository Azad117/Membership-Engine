package com.fsa.membership_engine.controller;

import com.fsa.membership_engine.dto.FeatureStatusDTO;
import com.fsa.membership_engine.entity.Feature;
import com.fsa.membership_engine.entity.Users;
import com.fsa.membership_engine.repository.FeatureRepository;
import com.fsa.membership_engine.repository.UserRepository;
import com.fsa.membership_engine.service.AccessControlService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/feature")
public class FeatureController {

    private final UserRepository userRepository;
    private final FeatureRepository featureRepository;
    private final AccessControlService accessControlService;


    FeatureController(UserRepository userRepository, FeatureRepository featureRepository, AccessControlService accessControlService) {
        this.userRepository = userRepository;
        this.featureRepository = featureRepository;
        this.accessControlService = accessControlService;
    }

    @GetMapping()
    public ResponseEntity<List<FeatureStatusDTO>> getAllFeatures(Authentication authentication) {

        Users user = userRepository
                .findByEmail(authentication.getName());

        List<Feature> allFeatures = featureRepository.findAll();

        List<FeatureStatusDTO> response = allFeatures.stream()
                .map(feature -> FeatureStatusDTO.builder()
                        .name(feature.getName())
                        .description(feature.getDescription())
                        .unlocked(accessControlService.hasAccess(user, feature.getName()))
                        .build()
                )
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{featureName}")
    public ResponseEntity<String> accessFeature(
            @PathVariable String featureName,
            Authentication authentication) {

        Users user = userRepository
                .findByEmail(authentication.getName());

        boolean allowed = accessControlService.hasAccess(user, featureName);

        if (!allowed) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Upgrade Required");
        }

        return ResponseEntity.ok("Access Granted to " + featureName);
    }
}
