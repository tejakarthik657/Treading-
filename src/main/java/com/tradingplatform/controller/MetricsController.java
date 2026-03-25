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


import com.tradingplatform.model.entity.User;
import com.tradingplatform.model.entity.UserMetrics;
import com.tradingplatform.repository.UserMetricsRepository;
import com.tradingplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/metrics")
@RequiredArgsConstructor
public class MetricsController {
    
    private final UserMetricsRepository metricsRepository;
    private final UserRepository userRepository;
    
    /**
     * Get today's metrics
     */
    @GetMapping("/today")
    public ResponseEntity<?> getTodayMetrics(Authentication auth) {
        User user = getCurrentUser(auth);
        
        UserMetrics metrics = metricsRepository
                .findByUserAndDate(user, LocalDate.now())
                .orElse(UserMetrics.builder()
                        .user(user)
                        .date(LocalDate.now())
                        .build());
        
        return ResponseEntity.ok(metrics);
    }
    
    /**
     * Get metrics for specific date
     */
    @GetMapping("/date/{date}")
    public ResponseEntity<?> getMetricsByDate(
            Authentication auth,
            @PathVariable String date
    ) {
        User user = getCurrentUser(auth);
        LocalDate targetDate = LocalDate.parse(date);
        
        UserMetrics metrics = metricsRepository
                .findByUserAndDate(user, targetDate)
                .orElse(null);
        
        if (metrics == null) {
            return ResponseEntity.ok(Map.of(
                "message", "No trades on this date",
                "date", date
            ));
        }
        
        return ResponseEntity.ok(metrics);
    }
    
    /**
     * Get metrics history (last 30 days)
     */
    @GetMapping("/history")
    public ResponseEntity<?> getMetricsHistory(
            Authentication auth,
            @RequestParam(defaultValue = "30") int days
    ) {
        User user = getCurrentUser(auth);
        
        List<UserMetrics> metrics = metricsRepository
                .findByUserOrderByDateDesc(user)
                .stream()
                .limit(days)
                .toList();
        
        return ResponseEntity.ok(metrics);
    }
    
    /**
     * Get performance summary
     */
    @GetMapping("/summary")
    public ResponseEntity<?> getPerformanceSummary(Authentication auth) {
        User user = getCurrentUser(auth);
        
        List<UserMetrics> allMetrics = metricsRepository
                .findByUserOrderByDateDesc(user);
        
        if (allMetrics.isEmpty()) {
            return ResponseEntity.ok(Map.of(
                "message", "No trading history yet"
            ));
        }
        
        // Calculate aggregates
        int totalTrades = allMetrics.stream()
                .mapToInt(UserMetrics::getTradesCount)
                .sum();
        
        int totalProfitableTrades = allMetrics.stream()
                .mapToInt(UserMetrics::getProfitableTrades)
                .sum();
        
        double overallWinRate = totalTrades > 0 
                ? (totalProfitableTrades * 100.0 / totalTrades) 
                : 0.0;
        
        int bestTradingScore = allMetrics.stream()
                .mapToInt(UserMetrics::getTradingScore)
                .max()
                .orElse(0);
        
        int currentTradingScore = allMetrics.get(0).getTradingScore();
        
        int maxConsecutiveWins = allMetrics.stream()
                .mapToInt(UserMetrics::getConsecutiveWins)
                .max()
                .orElse(0);
        
        int maxConsecutiveLosses = allMetrics.stream()
                .mapToInt(UserMetrics::getConsecutiveLosses)
                .max()
                .orElse(0);
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalTradingDays", allMetrics.size());
        summary.put("totalTrades", totalTrades);
        summary.put("totalProfitableTrades", totalProfitableTrades);
        summary.put("overallWinRate", String.format("%.2f", overallWinRate));
        summary.put("currentTradingScore", currentTradingScore);
        summary.put("bestTradingScore", bestTradingScore);
        summary.put("maxWinStreak", maxConsecutiveWins);
        summary.put("maxLossStreak", maxConsecutiveLosses);
        
        return ResponseEntity.ok(summary);
    }
    
    /**
     * Get trading score trend (last 7 days)
     */
    @GetMapping("/score-trend")
    public ResponseEntity<?> getScoreTrend(Authentication auth) {
        User user = getCurrentUser(auth);
        
        List<UserMetrics> last7Days = metricsRepository
                .findByUserOrderByDateDesc(user)
                .stream()
                .limit(7)
                .sorted((a, b) -> a.getDate().compareTo(b.getDate()))
                .toList();
        
        List<Map<String, Object>> trend = last7Days.stream()
                .map(m -> Map.of(
                    "date", m.getDate().toString(),
                    "score", m.getTradingScore(),
                    "trades", m.getTradesCount(),
                    "winRate", m.getWinRate()
                ))
                .toList();
        
        return ResponseEntity.ok(trend);
    }
    
    private User getCurrentUser(Authentication auth) {
        String email = auth.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
