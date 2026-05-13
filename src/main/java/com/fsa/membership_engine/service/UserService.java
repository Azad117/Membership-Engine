package com.fsa.membership_engine.service;

import com.fsa.membership_engine.entity.Subscription;
import com.fsa.membership_engine.entity.Tier;
import com.fsa.membership_engine.entity.Users;
import com.fsa.membership_engine.exception.ResourceNotFoundException;
import com.fsa.membership_engine.repository.SubscriptionRepository;
import com.fsa.membership_engine.repository.TierRepository;
import com.fsa.membership_engine.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class UserService {

    private UserRepository userRepo;
    private AuthenticationManager authManager;
    private JWTService jwtService;
    private TierRepository tierRepository;
    private SubscriptionRepository subscriptionRepository;

    public UserService(UserRepository userRepo, AuthenticationManager authManager, JWTService jwtService,
                       TierRepository tierRepository, SubscriptionRepository subscriptionRepository) {
        this.userRepo = userRepo;
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.tierRepository = tierRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    public String verify(Users user) {
        Authentication authentication = authManager
                .authenticate(new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));

        if (authentication.isAuthenticated()) {
            return jwtService.generateToken(user.getEmail());
        }

        return "Failed";
    }

    public Users registerUser(Users user) {
        user.setPassword(encoder.encode(user.getPassword()));
        Users savedUser = userRepo.save(user);

        // Assign default Free/Starter Tier
        Tier freeTier = tierRepository.findAll().stream()
                .filter(t -> t.getName().equalsIgnoreCase("STARTER") || t.getName().equalsIgnoreCase("FREE"))
                .findFirst()
                .orElse(null);

        if (freeTier != null) {
            Subscription sub = new Subscription();
            sub.setUser(savedUser);
            sub.setTier(freeTier);
            sub.setStartDate(LocalDate.now());
            sub.setExpiryDate(LocalDate.now().plusDays(freeTier.getDurationDays() > 0 ? freeTier.getDurationDays() : 3650)); // default 10 years if 0
            sub.setStatus("ACTIVE");
            subscriptionRepository.save(sub);
        }

        return savedUser;
    }

    public Users getUserByEmail(String email) {
        Users user = userRepo.findByEmail(email);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with email: " + email);
        }
        return user;
    }

    public boolean existsByEmail(String email) {
        return userRepo.findByEmail(email) != null;
    }
}
