package com.tradingplatform.service;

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


import com.tradingplatform.model.dto.request.CreateOrderRequest;
import com.tradingplatform.model.entity.*;
import com.tradingplatform.model.enums.OrderSide;
import com.tradingplatform.model.enums.OrderStatus;
import com.tradingplatform.model.enums.OrderType;
import com.tradingplatform.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class TradingService {
    
    private final OrderRepository orderRepository;
    private final TradeRepository tradeRepository;
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final LiveQuoteRepository liveQuoteRepository;
    private final PortfolioRepository portfolioRepository;
    private final NotificationService notificationService;
    
    @Value("${trading.commission-rate}")
    private BigDecimal commissionRate;
    
    @Transactional
    public Order createOrder(UUID userId, CreateOrderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new RuntimeException("Company not found"));
        
        LiveQuote quote = liveQuoteRepository.findByCompany(company)
                .orElseThrow(() -> new RuntimeException("No price quote available"));
        
        // Determine execution price
        BigDecimal executionPrice = determineExecutionPrice(request.getOrderType(), request.getPrice(), quote);
        
        // Calculate total cost
        BigDecimal totalCost = executionPrice.multiply(BigDecimal.valueOf(request.getQuantity()));
        BigDecimal commission = totalCost.multiply(commissionRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = totalCost.add(commission);
        
        // Validate order
        validateOrder(user, company, request.getSide(), request.getQuantity(), totalAmount);
        
        // Create order
        Order order = Order.builder()
                .user(user)
                .company(company)
                .orderType(request.getOrderType())
                .side(request.getSide())
                .quantity(request.getQuantity())
                .price(request.getPrice())
                .stopPrice(request.getStopPrice())
                .commission(commission)
                .build();
        
        order = orderRepository.save(order);
        
        // Execute market orders immediately
        if (request.getOrderType() == OrderType.MARKET) {
            executeOrder(order, executionPrice);
        }
        
        log.info("Order created: {} - {} {} shares of {} at {}", 
                order.getId(), order.getSide(), order.getQuantity(), company.getSymbol(), executionPrice);
        
        return order;
    }
    
    private BigDecimal determineExecutionPrice(OrderType orderType, BigDecimal limitPrice, LiveQuote quote) {
        if (orderType == OrderType.MARKET) {
            return quote.getLastPrice();
        } else if (orderType == OrderType.LIMIT) {
            return limitPrice;
        }
        return quote.getLastPrice();
    }
    
    private void validateOrder(User user, Company company, OrderSide side, Integer quantity, BigDecimal totalAmount) {
        if (side == OrderSide.BUY) {
            if (user.getCurrentBalance().compareTo(totalAmount) < 0) {
                throw new RuntimeException("Insufficient balance");
            }
        } else if (side == OrderSide.SELL) {
            PortfolioHolding holding = portfolioRepository.findByUserAndCompany(user, company)
                    .orElseThrow(() -> new RuntimeException("No shares to sell"));
            
            if (holding.getQuantity() < quantity) {
                throw new RuntimeException("Insufficient shares");
            }
        }
    }
    
    @Transactional
    public void executeOrder(Order order, BigDecimal executionPrice) {
        BigDecimal totalAmount = executionPrice.multiply(BigDecimal.valueOf(order.getQuantity()));
        
        // Create trade record
        Trade trade = Trade.builder()
                .order(order)
                .user(order.getUser())
                .company(order.getCompany())
                .quantity(order.getQuantity())
                .price(executionPrice)
                .side(order.getSide())
                .totalAmount(totalAmount)
                .commission(order.getCommission())
                .build();
        
        tradeRepository.save(trade);
        
        // Update order status
        order.setStatus(OrderStatus.FILLED);
        order.setFilledQuantity(order.getQuantity());
        order.setAverageFillPrice(executionPrice);
        order.setTotalCost(totalAmount);
        order.setFilledAt(LocalDateTime.now());
        orderRepository.save(order);
        
        // Update user balance
        User user = order.getUser();
        if (order.getSide() == OrderSide.BUY) {
            BigDecimal deduction = totalAmount.add(order.getCommission());
            user.setCurrentBalance(user.getCurrentBalance().subtract(deduction));
            updatePortfolioBuy(user, order.getCompany(), order.getQuantity(), executionPrice);
        } else {
            BigDecimal credit = totalAmount.subtract(order.getCommission());
            user.setCurrentBalance(user.getCurrentBalance().add(credit));
            updatePortfolioSell(user, order.getCompany(), order.getQuantity(), executionPrice);
        }
        userRepository.save(user);
        
        // Send notification
        notificationService.createTradeNotification(user, order, executionPrice);
        
        log.info("Order executed: {} at price {}", order.getId(), executionPrice);
    }
    
    private void updatePortfolioBuy(User user, Company company, Integer quantity, BigDecimal price) {
        PortfolioHolding holding = portfolioRepository.findByUserAndCompany(user, company)
                .orElse(null);
        
        if (holding == null) {
            // Create new holding
            holding = PortfolioHolding.builder()
                    .user(user)
                    .company(company)
                    .quantity(quantity)
                    .averageBuyPrice(price)
                    .totalInvested(price.multiply(BigDecimal.valueOf(quantity)))
                    .firstBoughtAt(LocalDateTime.now())
                    .lastUpdated(LocalDateTime.now())
                    .build();
        } else {
            // Update existing holding
            BigDecimal newTotalInvested = holding.getTotalInvested()
                    .add(price.multiply(BigDecimal.valueOf(quantity)));
            Integer newQuantity = holding.getQuantity() + quantity;
            BigDecimal newAvgPrice = newTotalInvested.divide(BigDecimal.valueOf(newQuantity), 2, RoundingMode.HALF_UP);
            
            holding.setQuantity(newQuantity);
            holding.setAverageBuyPrice(newAvgPrice);
            holding.setTotalInvested(newTotalInvested);
            holding.setLastUpdated(LocalDateTime.now());
        }
        
        portfolioRepository.save(holding);
    }
    
    private void updatePortfolioSell(User user, Company company, Integer quantity, BigDecimal price) {
        PortfolioHolding holding = portfolioRepository.findByUserAndCompany(user, company)
                .orElseThrow(() -> new RuntimeException("No holding found"));
        
        // Calculate realized P&L
        BigDecimal realizedPnL = price.subtract(holding.getAverageBuyPrice())
                .multiply(BigDecimal.valueOf(quantity));
        
        Integer newQuantity = holding.getQuantity() - quantity;
        
        if (newQuantity == 0) {
            // Remove holding
            portfolioRepository.delete(holding);
        } else {
            // Update holding
            BigDecimal newTotalInvested = holding.getAverageBuyPrice()
                    .multiply(BigDecimal.valueOf(newQuantity));
            
            holding.setQuantity(newQuantity);
            holding.setTotalInvested(newTotalInvested);
            holding.setRealizedPnl(holding.getRealizedPnl().add(realizedPnL));
            holding.setLastUpdated(LocalDateTime.now());
            portfolioRepository.save(holding);
        }
        
        // Update user total P&L
        user.setTotalProfitLoss(user.getTotalProfitLoss().add(realizedPnL));
        userRepository.save(user);
    }
    
    @Transactional
    public void cancelOrder(UUID userId, UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        if (!order.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }
        
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Cannot cancel order in status: " + order.getStatus());
        }
        
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        
        log.info("Order cancelled: {}", orderId);
    }
}
