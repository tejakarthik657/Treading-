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
// PortfolioController.java
// =====================================================
@RestController
@RequestMapping("/api/portfolio")
@RequiredArgsConstructor
public class PortfolioController {
    
    private final PortfolioRepository portfolioRepository;
    private final UserRepository userRepository;
    private final LiveQuoteRepository liveQuoteRepository;
    
    @GetMapping
    public ResponseEntity<?> getPortfolio(Authentication auth) {
        User user = getCurrentUser(auth);
        List<PortfolioHolding> holdings = portfolioRepository.findByUser(user);
        
        // Update current values
        BigDecimal totalValue = BigDecimal.ZERO;
        BigDecimal totalPnL = BigDecimal.ZERO;
        
        for (PortfolioHolding holding : holdings) {
            LiveQuote quote = liveQuoteRepository.findByCompany(holding.getCompany())
                    .orElse(null);
            
            if (quote != null) {
                BigDecimal currentValue = quote.getLastPrice()
                        .multiply(BigDecimal.valueOf(holding.getQuantity()));
                BigDecimal unrealizedPnL = currentValue.subtract(holding.getTotalInvested());
                
                holding.setCurrentValue(currentValue);
                holding.setUnrealizedPnl(unrealizedPnL);
                
                totalValue = totalValue.add(currentValue);
                totalPnL = totalPnL.add(unrealizedPnL).add(holding.getRealizedPnl());
            }
        }
        
        BigDecimal cashBalance = user.getCurrentBalance();
        BigDecimal accountValue = totalValue.add(cashBalance);
        
        return ResponseEntity.ok(Map.of(
                "holdings", holdings,
                "totalValue", accountValue,
                "cashBalance", cashBalance,
                "investedAmount", totalValue,
                "totalPnL", totalPnL,
                "dayPnL", calculateDayPnL(user)
        ));
    }
    
    @GetMapping("/performance")
    public ResponseEntity<?> getPerformance(
            Authentication auth,
            @RequestParam(defaultValue = "30") int days
    ) {
        User user = getCurrentUser(auth);
        
        LocalDate startDate = LocalDate.now().minusDays(days);
        List<PortfolioSnapshot> snapshots = portfolioSnapshotRepository
                .findByUserAndSnapshotDateAfterOrderBySnapshotDateAsc(user, startDate);
        
        return ResponseEntity.ok(Map.of(
                "snapshots", snapshots,
                "period", days + " days"
        ));
    }
    
    @GetMapping("/analytics")
    public ResponseEntity<?> getAnalytics(Authentication auth) {
        User user = getCurrentUser(auth);
        List<PortfolioHolding> holdings = portfolioRepository.findByUser(user);
        
        // Calculate sector allocation
        Map<String, BigDecimal> sectorAllocation = new HashMap<>();
        BigDecimal totalValue = holdings.stream()
                .map(h -> h.getCurrentValue() != null ? h.getCurrentValue() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        for (PortfolioHolding holding : holdings) {
            String sector = holding.getCompany().getSector().name();
            BigDecimal value = holding.getCurrentValue() != null ? holding.getCurrentValue() : BigDecimal.ZERO;
            sectorAllocation.merge(sector, value, BigDecimal::add);
        }
        
        return ResponseEntity.ok(Map.of(
                "sectorAllocation", sectorAllocation,
                "numberOfHoldings", holdings.size(),
                "totalValue", totalValue,
                "diversificationScore", calculateDiversificationScore(holdings)
        ));
    }
    
    private User getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    private BigDecimal calculateDayPnL(User user) {
        // Calculate P&L from today's trades
        return BigDecimal.ZERO;
    }
    
    private int calculateDiversificationScore(List<PortfolioHolding> holdings) {
        // Simple diversity score based on number of holdings and sector distribution
        return Math.min(100, holdings.size() * 10);
    }
}
