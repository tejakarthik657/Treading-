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
// TradingController.java
// =====================================================
@RestController
@RequestMapping("/api/trading")
@RequiredArgsConstructor
public class TradingController {
    
    private final TradingService tradingService;
    private final OrderRepository orderRepository;
    private final TradeRepository tradeRepository;
    private final UserRepository userRepository;
    
    @PostMapping("/orders")
    public ResponseEntity<?> createOrder(
            Authentication auth,
            @Valid @RequestBody CreateOrderRequest request
    ) {
        User user = getCurrentUser(auth);
        Order order = tradingService.createOrder(user.getId(), request);
        
        return ResponseEntity.status(201).json(Map.of(
                "message", "Order created successfully",
                "order", order
        ));
    }
    
    @GetMapping("/orders")
    public ResponseEntity<?> getOrders(
            Authentication auth,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        User user = getCurrentUser(auth);
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
        
        Page<Order> orders;
        if (status != null) {
            orders = orderRepository.findByUserAndStatus(user, status, pageRequest);
        } else {
            orders = orderRepository.findByUser(user, pageRequest);
        }
        
        return ResponseEntity.ok(Map.of(
                "orders", orders.getContent(),
                "currentPage", orders.getNumber(),
                "totalPages", orders.getTotalPages()
        ));
    }
    
    @GetMapping("/trades")
    public ResponseEntity<?> getTrades(
            Authentication auth,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        User user = getCurrentUser(auth);
        PageRequest pageRequest = PageRequest.of(page, size);
        
        Page<Trade> trades = tradeRepository.findByUserOrderByExecutedAtDesc(user, pageRequest);
        
        return ResponseEntity.ok(Map.of(
                "trades", trades.getContent(),
                "currentPage", trades.getNumber(),
                "totalPages", trades.getTotalPages()
        ));
    }
    
    @DeleteMapping("/orders/{id}")
    public ResponseEntity<?> cancelOrder(Authentication auth, @PathVariable UUID id) {
        User user = getCurrentUser(auth);
        tradingService.cancelOrder(user.getId(), id);
        
        return ResponseEntity.ok(Map.of("message", "Order cancelled successfully"));
    }
    
    @GetMapping("/stats")
    public ResponseEntity<?> getTradingStats(Authentication auth) {
        User user = getCurrentUser(auth);
        
        List<Trade> allTrades = tradeRepository.findByUser(user);
        
        int totalTrades = allTrades.size();
        int profitableTrades = (int) allTrades.stream()
                .filter(t -> calculatePnL(t).compareTo(BigDecimal.ZERO) > 0)
                .count();
        
        BigDecimal totalPnL = allTrades.stream()
                .map(this::calculatePnL)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return ResponseEntity.ok(Map.of(
                "totalTrades", totalTrades,
                "profitableTrades", profitableTrades,
                "winRate", totalTrades > 0 ? (profitableTrades * 100.0 / totalTrades) : 0,
                "totalPnL", totalPnL
        ));
    }
    
    private User getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    private BigDecimal calculatePnL(Trade trade) {
        // Simplified P&L calculation
        return BigDecimal.ZERO;
    }
}
