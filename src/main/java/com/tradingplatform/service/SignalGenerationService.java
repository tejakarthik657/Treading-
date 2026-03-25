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


import com.tradingplatform.algorithm.TradingStrategy;
import com.tradingplatform.model.entity.*;
import com.tradingplatform.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class SignalGenerationService {
    
    private final List<TradingStrategy> strategies; // Auto-injected by Spring
    private final CompanyRepository companyRepository;
    private final StockPriceRepository stockPriceRepository;
    private final TradingSignalRepository signalRepository;
    private final TradingAlgorithmRepository algorithmRepository;
    
    @Scheduled(fixedDelay = 60000) // Every minute
    @Transactional
    public void generateSignals() {
        log.info("🧠 Generating trading signals...");
        
        List<Company> activeCompanies = companyRepository.findByStatus(CompanyStatus.ACTIVE);
        
        for (Company company : activeCompanies) {
            try {
                List<StockPrice> historicalData = stockPriceRepository
                        .findTop100ByCompanyOrderByTimestampDesc(company);
                
                if (historicalData.isEmpty()) continue;
                
                // Reverse to chronological order
                java.util.Collections.reverse(historicalData);
                
                for (TradingStrategy strategy : strategies) {
                    TradingSignal signal = strategy.generateSignal(company, historicalData);
                    
                    if (signal != null) {
                        // Find algorithm
                        TradingAlgorithm algorithm = algorithmRepository
                                .findByCode(strategy.getStrategyCode())
                                .orElse(null);
                        
                        if (algorithm != null) {
                            signal.setAlgorithm(algorithm);
                        }
                        
                        signal.setExpiresAt(LocalDateTime.now().plusHours(24));
                        signalRepository.save(signal);
                        
                        log.debug("Signal generated: {} for {} - {}", 
                                signal.getSignalType(), company.getSymbol(), strategy.getStrategyName());
                    }
                }
            } catch (Exception e) {
                log.error("Error generating signals for {}: {}", company.getSymbol(), e.getMessage());
            }
        }
    }
}
