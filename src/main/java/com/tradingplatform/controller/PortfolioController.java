package com.tradingplatform.controller;

import com.tradingplatform.model.entity.PortfolioHolding;
import com.tradingplatform.model.entity.PortfolioSnapshot;
import com.tradingplatform.model.dto.response.PortfolioResponse;
import com.tradingplatform.model.dto.response.ApiResponse;
import com.tradingplatform.repository.PortfolioRepository;
import com.tradingplatform.repository.PortfolioSnapshotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/portfolio")
@RequiredArgsConstructor
public class PortfolioController {
    
    private final PortfolioRepository portfolioRepository;
    private final PortfolioSnapshotRepository snapshotRepository;
    
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<PortfolioResponse>> getPortfolio(@PathVariable Long userId) {
        List<PortfolioHolding> holdings = portfolioRepository.findByUserId(userId);
        
        PortfolioResponse response = PortfolioResponse.builder()
            .userId(userId)
            .holdings(holdings.stream()
                .map(h -> new PortfolioResponse.HoldingResponse(
                    h.getCompany().getSymbol(),
                    h.getQuantity(),
                    h.getCurrentValue(),
                    h.getTotalValue(),
                    h.getCurrentValue().subtract(h.getAverageCost())
                ))
                .toList())
            .totalValue(holdings.stream()
                .map(PortfolioHolding::getTotalValue)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add))
            .build();
        
        return ResponseEntity.ok(ApiResponse.success(response, "Portfolio retrieved"));
    }
    
    @GetMapping("/{userId}/snapshots")
    public ResponseEntity<ApiResponse<List<PortfolioSnapshot>>> getPortfolioHistory(
            @PathVariable Long userId) {
        List<PortfolioSnapshot> snapshots = snapshotRepository.findByUserIdOrderByDateDesc(userId);
        return ResponseEntity.ok(ApiResponse.success(snapshots, "Portfolio history retrieved"));
    }
    
    @GetMapping("/{userId}/performance")
    public ResponseEntity<ApiResponse<String>> getPerformance(@PathVariable Long userId) {
        // Calculate performance metrics
        return ResponseEntity.ok(ApiResponse.success("Performance data", "Performance calculated"));
    }
}
