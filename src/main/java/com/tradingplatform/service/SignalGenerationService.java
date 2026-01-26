package com.tradingplatform.service;

import com.tradingplatform.algorithm.TradingStrategy;
import com.tradingplatform.algorithm.strategies.*;
import com.tradingplatform.model.entity.*;
import com.tradingplatform.model.dto.response.SignalResponse;
import com.tradingplatform.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Generates trading signals from registered algorithms.
 * Evaluates strategies against current market data and creates signals.
 */
@Service
@Slf4j
@Transactional
public class SignalGenerationService {
    
    private final TradingAlgorithmRepository algorithmRepository;
    private final StockPriceRepository stockPriceRepository;
    private final TradingSignalRepository signalRepository;
    private final CompanyRepository companyRepository;
    private final Map<String, Class<?>> strategyMap = new HashMap<>();
    
    public SignalGenerationService(
        TradingAlgorithmRepository algorithmRepository,
        StockPriceRepository stockPriceRepository,
        TradingSignalRepository signalRepository,
        CompanyRepository companyRepository
    ) {
        this.algorithmRepository = algorithmRepository;
        this.stockPriceRepository = stockPriceRepository;
        this.signalRepository = signalRepository;
        this.companyRepository = companyRepository;
        
        // Register strategy implementations
        strategyMap.put("SMA Crossover", SmaCrossoverStrategy.class);
        strategyMap.put("RSI", RsiStrategy.class);
        strategyMap.put("MACD", MacdStrategy.class);
        strategyMap.put("Bollinger Bands", BollingerBandsStrategy.class);
        strategyMap.put("Stochastic", StochasticStrategy.class);
    }
    
    /**
     * Generate signals for all active algorithms
     */
    public void generateSignals() {
        List<TradingAlgorithm> algorithms = algorithmRepository.findAll();
        List<Company> companies = companyRepository.findAll();
        
        for (TradingAlgorithm algorithm : algorithms) {
            for (Company company : companies) {
                try {
                    generateSignalForAlgorithmCompany(algorithm, company);
                } catch (Exception e) {
                    log.error("Error generating signal for {} on {}: {}", 
                        algorithm.getName(), company.getSymbol(), e.getMessage());
                }
            }
        }
    }
    
    private void generateSignalForAlgorithmCompany(TradingAlgorithm algorithm, Company company) {
        // Get recent prices
        List<StockPrice> prices = stockPriceRepository.findByCompanyIdOrderByPriceDateDesc(company.getId())
            .stream()
            .limit(200)
            .collect(Collectors.toList());
        
        if (prices.isEmpty()) return;
        
        Collections.reverse(prices);
        
        // Extract price data
        List<BigDecimal> priceList = prices.stream()
            .map(p -> p.getClose())
            .collect(Collectors.toList());
        
        List<Long> volumes = prices.stream()
            .map(p -> p.getVolume())
            .collect(Collectors.toList());
        
        // Get strategy and generate signal
        TradingStrategy strategy = getStrategyInstance(algorithm.getName());
        if (strategy == null) return;
        
        SignalResponse signalResponse = strategy.generateSignal(priceList, volumes, company.getCurrentPrice());
        if (signalResponse == null) return;
        
        // Save signal
        TradingSignal signal = TradingSignal.builder()
            .algorithm(algorithm)
            .company(company)
            .signalType(signalResponse.getSignalType())
            .confidence(signalResponse.getSignalStrength())
            .confidence(signalResponse.getConfidenceScore())
            .priceAtSignal(signalResponse.getPriceAtSignal())
            .targetPrice(signalResponse.getTargetPrice())
            .stopLoss(signalResponse.getStopLossPrice())
            .timeframe(signalResponse.getTimeframe())
            .build();
        
        signalRepository.save(signal);
        
        log.debug("Generated signal for {} - {} ({})", 
            algorithm.getName(), company.getSymbol(), signalResponse.getSignalType());
    }
    
    private TradingStrategy getStrategyInstance(String strategyName) {
        try {
            Class<?> strategyClass = strategyMap.get(strategyName);
            if (strategyClass == null) {
                log.warn("Unknown strategy: {}", strategyName);
                return null;
            }
            return (TradingStrategy) strategyClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            log.error("Error instantiating strategy {}: {}", strategyName, e.getMessage());
            return null;
        }
    }
    
    /**
     * Get latest signal for a company
     */
    public Optional<TradingSignal> getLatestSignal(Long algorithmId, Long companyId) {
        List<TradingSignal> signals = signalRepository.findByAlgorithmIdAndCompanyId(algorithmId, companyId);
        return signals.stream().max(Comparator.comparing(TradingSignal::getCreatedAt));
    }
}
