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


import com.tradingplatform.model.entity.TradeInsight;
import com.tradingplatform.model.entity.User;
import com.tradingplatform.repository.TradeInsightRepository;
import com.tradingplatform.repository.UserRepository;
import com.tradingplatform.service.InsightGenerationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/insights")
@RequiredArgsConstructor
public class InsightController {
    
    private final TradeInsightRepository insightRepository;
    private final UserRepository userRepository;
    private final InsightGenerationService insightService;
    
    /**
     * Get all insights for current user
     */
    @GetMapping
    public ResponseEntity<?> getUserInsights(
            Authentication auth,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        User user = getCurrentUser(auth);
        
        PageRequest pageRequest = PageRequest.of(
            page, 
            size, 
            Sort.by("createdAt").descending()
        );
        
        Page<TradeInsight> insights = insightRepository
                .findAll((root, query, cb) -> 
                    cb.equal(root.get("user"), user), pageRequest);
        
        Map<String, Object> response = new HashMap<>();
        response.put("insights", insights.getContent());
        response.put("currentPage", insights.getNumber());
        response.put("totalPages", insights.getTotalPages());
        response.put("totalItems", insights.getTotalElements());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get insights by type (RISK, BEHAVIOR, PERFORMANCE, EDUCATION)
     */
    @GetMapping("/type/{type}")
    public ResponseEntity<?> getInsightsByType(
            Authentication auth,
            @PathVariable String type
    ) {
        User user = getCurrentUser(auth);
        List<TradeInsight> insights = insightRepository.findByUserAndType(user, type);
        return ResponseEntity.ok(insights);
    }
    
    /**
     * Get unread insights count
     */
    @GetMapping("/unread-count")
    public ResponseEntity<?> getUnreadCount(Authentication auth) {
        User user = getCurrentUser(auth);
        Long count = insightRepository.countByUserAndIsReadFalse(user);
        
        Map<String, Object> response = new HashMap<>();
        response.put("unreadCount", count);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Mark insight as read
     */
    @PutMapping("/{id}/read")
    public ResponseEntity<?> markAsRead(
            Authentication auth,
            @PathVariable UUID id
    ) {
        User user = getCurrentUser(auth);
        
        TradeInsight insight = insightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Insight not found"));
        
        if (!insight.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body("Unauthorized");
        }
        
        insight.setIsRead(true);
        insightRepository.save(insight);
        
        return ResponseEntity.ok(insight);
    }
    
    /**
     * Dismiss insight
     */
    @PutMapping("/{id}/dismiss")
    public ResponseEntity<?> dismissInsight(
            Authentication auth,
            @PathVariable UUID id
    ) {
        User user = getCurrentUser(auth);
        
        TradeInsight insight = insightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Insight not found"));
        
        if (!insight.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body("Unauthorized");
        }
        
        insight.setIsDismissed(true);
        insightRepository.save(insight);
        
        return ResponseEntity.ok(insight);
    }
    
    /**
     * Get insight summary/statistics
     */
    @GetMapping("/summary")
    public ResponseEntity<?> getInsightSummary(Authentication auth) {
        User user = getCurrentUser(auth);
        
        List<TradeInsight> allInsights = insightRepository
                .findByUserOrderByCreatedAtDesc(user);
        
        long riskCount = allInsights.stream()
                .filter(i -> "RISK".equals(i.getType()))
                .count();
        
        long behaviorCount = allInsights.stream()
                .filter(i -> "BEHAVIOR".equals(i.getType()))
                .count();
        
        long performanceCount = allInsights.stream()
                .filter(i -> "PERFORMANCE".equals(i.getType()))
                .count();
        
        long educationCount = allInsights.stream()
                .filter(i -> "EDUCATION".equals(i.getType()))
                .count();
        
        long criticalCount = allInsights.stream()
                .filter(i -> "CRITICAL".equals(i.getSeverity()))
                .count();
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalInsights", allInsights.size());
        summary.put("riskInsights", riskCount);
        summary.put("behaviorInsights", behaviorCount);
        summary.put("performanceInsights", performanceCount);
        summary.put("educationInsights", educationCount);
        summary.put("criticalInsights", criticalCount);
        
        return ResponseEntity.ok(summary);
    }
    
    /**
     * Manually trigger insight generation for current user
     * (Useful for testing)
     */
    @PostMapping("/generate")
    public ResponseEntity<?> generateInsights(Authentication auth) {
        User user = getCurrentUser(auth);
        insightService.generateInsightsForUser(user);
        
        return ResponseEntity.ok(Map.of(
            "message", "Insights generated successfully"
        ));
    }
    
    private User getCurrentUser(Authentication auth) {
        String email = auth.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
