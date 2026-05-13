package com.fsa.membership_engine.controller;

import com.fsa.membership_engine.dto.AuthResponse;
import com.fsa.membership_engine.dto.LoginRequest;
import com.fsa.membership_engine.entity.Subscription;
import com.fsa.membership_engine.entity.Users;
import com.fsa.membership_engine.service.JWTService;
import com.fsa.membership_engine.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequiredArgsConstructor
public class AuthController {

        private final AuthenticationManager authenticationManager;
        private final JWTService jwtService;
        private final UserService userService;

        @PostMapping("/login")
        public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {

                Authentication authentication = authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(
                                                request.getEmail(),
                                                request.getPassword()));

                if (!authentication.isAuthenticated()) {
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
                }

                // Delegate securely fetching user payload details to the service
                Users user = userService.getUserByEmail(request.getEmail());
                Subscription subscription = user.getSubscription();

                String token = jwtService.generateToken(user.getEmail());

                AuthResponse response = AuthResponse.builder()
                                .token(token)
                                .email(user.getEmail())
                                .tier(subscription != null && subscription.getTier() != null
                                                ? subscription.getTier().getName()
                                                : "None")
                                .expiryDate(subscription != null && subscription.getExpiryDate() != null
                                                ? subscription.getExpiryDate().toString()
                                                : "N/A")
                                .build();

                return ResponseEntity.ok(response);
        }

        @PostMapping("/register")
        public ResponseEntity<String> register(@Valid @RequestBody LoginRequest request) {

                if (userService.existsByEmail(request.getEmail())) {
                        return ResponseEntity.badRequest().body("Email already exists");
                }

                Users newUser = new Users();
                newUser.setEmail(request.getEmail());
                newUser.setPassword(request.getPassword());

                userService.registerUser(newUser);

                return ResponseEntity.ok("User registered successfully");
        }
}