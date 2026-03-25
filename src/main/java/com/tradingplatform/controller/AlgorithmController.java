package com.tradingplatform.controller;

import com.tradingplatform.model.entity.*;
import com.tradingplatform.model.enums.*;
import com.tradingplatform.model.dto.request.*;
import com.tradingplatform.model.dto.response.*;
import com.tradingplatform.repository.*;
import com.tradingplatform.service.*;
import com.tradingplatform.security.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.security.core.Authentication;
import jakarta.validation.Valid;
import java.util.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.stream.Collectors;


import com.tradingplatform.model.entity.Company;
import com.tradingplatform.model.entity.StockPrice;
import com.tradingplatform.model.enums.CompanyStatus;
import com.tradingplatform.repository.CompanyRepository;
import com.tradingplatform.repository.StockPriceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

// =====================================================
// AlgorithmController.java
// =====================================================
@RestController
@RequestMapping("/api/algorithms")
@RequiredArgsConstructor
public class AlgorithmController {
    
    private final TradingAlgorithmRepository algorithmRepository;
    private final TradingSignalRepository signalRepository;
    private final UserAlgorithmSubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    
    @GetMapping
    public ResponseEntity<?> getAllAlgorithms(
            @RequestParam(required = false) AlgorithmCategory category
    ) {
        List<TradingAlgorithm> algorithms;
        
        if (category != null) {
            algorithms = algorithmRepository.findByCategoryAndIsActiveTrue(category);
        } else {
            algorithms = algorithmRepository.findByIsActiveTrue();
        }
        
        return ResponseEntity.ok(algorithms);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getAlgorithmById(@PathVariable UUID id) {
        TradingAlgorithm algorithm = algorithmRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Algorithm not found"));
        return ResponseEntity.ok(algorithm);
    }
    
    @GetMapping("/{id}/signals")
    public ResponseEntity<?> getAlgorithmSignals(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        TradingAlgorithm algorithm = algorithmRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Algorithm not found"));
        
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("generatedAt").descending());
        
        Page<TradingSignal> signals = signalRepository.findByAlgorithmAndIsActiveTrue(
                algorithm, pageRequest
        );
        
        return ResponseEntity.ok(Map.of(
                "signals", signals.getContent(),
                "currentPage", signals.getNumber(),
                "totalPages", signals.getTotalPages()
        ));
    }
    
    @GetMapping("/signals/active")
    public ResponseEntity<?> getActiveSignals(Authentication auth) {
        User user = getCurrentUser(auth);
        
        // Get user's subscribed algorithms
        List<UserAlgorithmSubscription> subscriptions = subscriptionRepository
                .findByUserAndIsActiveTrue(user);
        
        List<UUID> algorithmIds = subscriptions.stream()
                .map(s -> s.getAlgorithm().getId())
                .collect(Collectors.toList());
        
        List<TradingSignal> signals = signalRepository
                .findByAlgorithmIdInAndIsActiveTrueOrderByGeneratedAtDesc(algorithmIds);
        
        return ResponseEntity.ok(signals);
    }
    
    @PostMapping("/{id}/subscribe")
    public ResponseEntity<?> subscribeToAlgorithm(
            Authentication auth,
            @PathVariable UUID id
    ) {
        User user = getCurrentUser(auth);
        TradingAlgorithm algorithm = algorithmRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Algorithm not found"));
        
        // Check if already subscribed
        Optional<UserAlgorithmSubscription> existing = subscriptionRepository
                .findByUserAndAlgorithm(user, algorithm);
        
        if (existing.isPresent()) {
            UserAlgorithmSubscription subscription = existing.get();
            subscription.setIsActive(true);
            subscriptionRepository.save(subscription);
        } else {
            UserAlgorithmSubscription subscription = UserAlgorithmSubscription.builder()
                    .user(user)
                    .algorithm(algorithm)
                    .isActive(true)
                    .build();
            subscriptionRepository.save(subscription);
        }
        
        return ResponseEntity.ok(Map.of("message", "Subscribed successfully"));
    }
    
    @DeleteMapping("/{id}/unsubscribe")
    public ResponseEntity<?> unsubscribeFromAlgorithm(
            Authentication auth,
            @PathVariable UUID id
    ) {
        User user = getCurrentUser(auth);
        TradingAlgorithm algorithm = algorithmRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Algorithm not found"));
        
        UserAlgorithmSubscription subscription = subscriptionRepository
                .findByUserAndAlgorithm(user, algorithm)
                .orElseThrow(() -> new RuntimeException("Not subscribed"));
        
        subscription.setIsActive(false);
        subscriptionRepository.save(subscription);
        
        return ResponseEntity.ok(Map.of("message", "Unsubscribed successfully"));
    }
    
    private User getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
