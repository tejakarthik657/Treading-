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


import com.tradingplatform.model.entity.Company;
import com.tradingplatform.model.entity.LiveQuote;
import com.tradingplatform.model.enums.CompanyStatus;
import com.tradingplatform.repository.CompanyRepository;
import com.tradingplatform.repository.LiveQuoteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Random;

@Service
@Slf4j
@RequiredArgsConstructor
public class PriceGenerationService {
    
    private final CompanyRepository companyRepository;
    private final LiveQuoteRepository liveQuoteRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final Random random = new Random();
    
    // Geometric Brownian Motion (GBM) Price Generator
    @Scheduled(fixedDelay = 5000) // Every 5 seconds
    @Transactional
    public void updatePrices() {
        if (!isMarketOpen()) {
            return;
        }
        
        List<Company> activeCompanies = companyRepository.findByStatus(CompanyStatus.ACTIVE);
        
        for (Company company : activeCompanies) {
            try {
                BigDecimal newPrice = generateNewPrice(company);
                updateCompanyPrice(company, newPrice);
            } catch (Exception e) {
                log.error("Error updating price for company {}: {}", company.getSymbol(), e.getMessage());
            }
        }
    }
    
    private BigDecimal generateNewPrice(Company company) {
        BigDecimal currentPrice = company.getCurrentPrice();
        BigDecimal volatility = company.getVolatility();
        BigDecimal drift = company.getDrift();
        
        // Time step (5 seconds in days)
        double dt = 5.0 / (60 * 60 * 24);
        
        // Generate random normal variable using Box-Muller transform
        double randomShock = generateNormalRandom();
        
        // GBM formula: dS = μ*S*dt + σ*S*√dt*dW
        double driftComponent = drift.doubleValue() * dt;
        double randomComponent = volatility.doubleValue() * Math.sqrt(dt) * randomShock;
        double change = driftComponent + randomComponent;
        
        // Calculate new price
        double newPriceValue = currentPrice.doubleValue() * (1 + change);
        
        // Add mean reversion to keep prices reasonable
        double targetPrice = company.getIpoPrice().doubleValue();
        double deviation = newPriceValue - targetPrice;
        double meanReversionSpeed = 0.001;
        newPriceValue -= deviation * meanReversionSpeed;
        
        // Ensure price doesn't go negative or too low
        newPriceValue = Math.max(newPriceValue, 0.01);
        
        return BigDecimal.valueOf(newPriceValue).setScale(2, RoundingMode.HALF_UP);
    }
    
    private double generateNormalRandom() {
        // Box-Muller transform for normal distribution N(0,1)
        double u1 = random.nextDouble();
        double u2 = random.nextDouble();
        return Math.sqrt(-2 * Math.log(u1)) * Math.cos(2 * Math.PI * u2);
    }
    
    private void updateCompanyPrice(Company company, BigDecimal newPrice) {
        LiveQuote quote = liveQuoteRepository.findByCompany(company)
                .orElseGet(() -> createInitialQuote(company));
        
        BigDecimal prevPrice = quote.getLastPrice();
        BigDecimal change = newPrice.subtract(prevPrice);
        BigDecimal changePercent = prevPrice.compareTo(BigDecimal.ZERO) != 0 
                ? change.divide(prevPrice, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;
        
        // Update quote
        quote.setLastPrice(newPrice);
        quote.setBidPrice(newPrice.multiply(BigDecimal.valueOf(0.999)).setScale(2, RoundingMode.HALF_UP));
        quote.setAskPrice(newPrice.multiply(BigDecimal.valueOf(1.001)).setScale(2, RoundingMode.HALF_UP));
        quote.setChangeAmount(change);
        quote.setChangePercent(changePercent.setScale(2, RoundingMode.HALF_UP));
        quote.setVolume(quote.getVolume() + (long)(random.nextInt(1000) + 500));
        quote.setUpdatedAt(LocalDateTime.now());
        
        liveQuoteRepository.save(quote);
        
        // Update company
        company.setCurrentPrice(newPrice);
        company.setDayHigh(company.getDayHigh() == null || newPrice.compareTo(company.getDayHigh()) > 0 
                ? newPrice : company.getDayHigh());
        company.setDayLow(company.getDayLow() == null || newPrice.compareTo(company.getDayLow()) < 0 
                ? newPrice : company.getDayLow());
        companyRepository.save(company);
        
        // Broadcast via WebSocket
        broadcastPriceUpdate(company.getSymbol(), quote);
    }
    
    private LiveQuote createInitialQuote(Company company) {
        BigDecimal price = company.getCurrentPrice();
        return LiveQuote.builder()
                .company(company)
                .lastPrice(price)
                .bidPrice(price.multiply(BigDecimal.valueOf(0.999)).setScale(2, RoundingMode.HALF_UP))
                .askPrice(price.multiply(BigDecimal.valueOf(1.001)).setScale(2, RoundingMode.HALF_UP))
                .volume(0L)
                .changeAmount(BigDecimal.ZERO)
                .changePercent(BigDecimal.ZERO)
                .updatedAt(LocalDateTime.now())
                .build();
    }
    
    private void broadcastPriceUpdate(String symbol, LiveQuote quote) {
        try {
            messagingTemplate.convertAndSend("/topic/prices/" + symbol, quote);
            messagingTemplate.convertAndSend("/topic/prices/all", quote);
        } catch (Exception e) {
            log.error("Error broadcasting price update for {}: {}", symbol, e.getMessage());
        }
    }
    
    private boolean isMarketOpen() {
        ZonedDateTime nyTime = ZonedDateTime.now(ZoneId.of("America/New_York"));
        int hour = nyTime.getHour();
        int dayOfWeek = nyTime.getDayOfWeek().getValue();
        
        // Monday-Friday, 9 AM - 4 PM EST
        return dayOfWeek >= 1 && dayOfWeek <= 5 && hour >= 9 && hour < 16;
    }
}
