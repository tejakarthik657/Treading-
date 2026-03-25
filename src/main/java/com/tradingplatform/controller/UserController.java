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
// UserController.java
// =====================================================
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserRepository userRepository;
    private final UserPreferencesRepository preferencesRepository;
    private final WatchlistRepository watchlistRepository;
    
    @GetMapping("/preferences")
    public ResponseEntity<?> getPreferences(Authentication auth) {
        User user = getCurrentUser(auth);
        UserPreferences prefs = preferencesRepository.findByUser(user)
                .orElse(null);
        return ResponseEntity.ok(prefs);
    }
    
    @PutMapping("/preferences")
    public ResponseEntity<?> updatePreferences(
            Authentication auth,
            @RequestBody UserPreferences preferences
    ) {
        User user = getCurrentUser(auth);
        UserPreferences existing = preferencesRepository.findByUser(user)
                .orElse(new UserPreferences());
        
        existing.setUser(user);
        existing.setTheme(preferences.getTheme());
        existing.setNotificationsEnabled(preferences.getNotificationsEnabled());
        existing.setEmailAlerts(preferences.getEmailAlerts());
        existing.setTradingAlerts(preferences.getTradingAlerts());
        
        preferencesRepository.save(existing);
        
        return ResponseEntity.ok(Map.of("message", "Preferences updated"));
    }
    
    @GetMapping("/watchlists")
    public ResponseEntity<?> getWatchlists(Authentication auth) {
        User user = getCurrentUser(auth);
        List<Watchlist> watchlists = watchlistRepository.findByUser(user);
        return ResponseEntity.ok(watchlists);
    }
    
    @PostMapping("/watchlists")
    public ResponseEntity<?> createWatchlist(
            Authentication auth,
            @RequestBody Map<String, String> body
    ) {
        User user = getCurrentUser(auth);
        
        Watchlist watchlist = Watchlist.builder()
                .user(user)
                .name(body.get("name"))
                .description(body.get("description"))
                .build();
        
        watchlistRepository.save(watchlist);
        
        return ResponseEntity.status(201).json(watchlist);
    }
    
    private User getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
