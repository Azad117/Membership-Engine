package com.fsa.membership_engine.controller;

import com.fsa.membership_engine.dto.AuthResponse;
import com.fsa.membership_engine.dto.LoginRequest;
import com.fsa.membership_engine.dto.UserResponseDTO;
import com.fsa.membership_engine.entity.Subscription;
import com.fsa.membership_engine.entity.Users;
import com.fsa.membership_engine.repository.UserRepository;
import com.fsa.membership_engine.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UsersController {

    private UserService userService;
    private UserRepository userRepository;

    public UsersController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    public UserResponseDTO getCurrentUser(Authentication authentication) {

        Users user = userRepository
                .findByEmail(authentication.getName());

        Subscription subscription = user.getSubscription();

        return UserResponseDTO.builder()
                .email(user.getEmail())
                .tier(subscription.getTier().getName())
                .expiryDate(subscription.getExpiryDate().toString())
                .features(
                        subscription.getTier().getFeatures()
                                .stream()
                                .map(f -> f.getName())
                                .toList()
                )
                .build();
    }


}
