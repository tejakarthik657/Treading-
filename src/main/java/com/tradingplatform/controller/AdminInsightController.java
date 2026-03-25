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


import com.tradingplatform.service.CompanyGeneratorService;
import com.tradingplatform.service.InsightGenerationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminInsightController {
    
    private final CompanyGeneratorService companyGenerator;
    private final InsightGenerationService insightService;
    
    /**
     * Generate all 150 fake companies (one-time setup)
     */
    @PostMapping("/generate-companies")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> generateCompanies() {
        companyGenerator.generateAllCompanies();
        
        return ResponseEntity.ok(Map.of(
            "message", "Successfully generated 150 companies with 1-year historical data",
            "status", "success"
        ));
    }
    
    /**
     * Manually trigger insight generation for all users
     */
    @PostMapping("/generate-insights")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> generateInsightsForAll() {
        insightService.generateInsightsForAllUsers();
        
        return ResponseEntity.ok(Map.of(
            "message", "Insights generated for all users",
            "status", "success"
        ));
    }
    
    /**
     * Get system statistics
     */
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getSystemStats() {
        // You can implement this to show:
        // - Total companies
        // - Total users
        // - Total trades today
        // - Total insights generated
        // - System health metrics
        
        return ResponseEntity.ok(Map.of(
            "status", "healthy",
            "message", "System running normally"
        ));
    }
}
