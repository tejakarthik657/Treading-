package com.tradingplatform.service;

import com.tradingplatform.model.entity.*;
import com.tradingplatform.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Generates realistic stock price movements and updates market data.
 * Uses random walk with drift model to simulate realistic price behavior.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PriceGenerationService {
    
    private final CompanyRepository companyRepository;
    private final StockPriceRepository stockPriceRepository;
    private final LiveQuoteRepository liveQuoteRepository;
    private final Random random = new Random();
    
    private static final BigDecimal DAILY_VOLATILITY = new BigDecimal("0.02"); // 2% daily
    private static final BigDecimal MEAN_RETURN = new BigDecimal("0.0005"); // 0.05% daily
    
    /**
     * Generate daily stock price for a company
     */
    public void generateDailyPrices() {
        List<Company> companies = companyRepository.findAll();
        
        for (Company company : companies) {
            try {
                generatePriceForCompany(company);
                updateLiveQuote(company);
            } catch (Exception e) {
                log.error("Error generating price for company {}: {}", company.getSymbol(), e.getMessage());
            }
        }
    }
    
    private void generatePriceForCompany(Company company) {
        // Get previous price or use current company price
        Optional<StockPrice> lastPrice = stockPriceRepository.findTopByCompanyIdOrderByPriceDateDesc(company.getId());
        
        BigDecimal prevClose = lastPrice.isPresent() 
            ? lastPrice.get().getClose() 
            : company.getCurrentPrice();
        
        // Generate new OHLCV using random walk with drift
        Map<String, BigDecimal> priceData = generateOHLCV(prevClose);
        
        StockPrice newPrice = StockPrice.builder()
            .company(company)
            .open(priceData.get("open"))
            .high(priceData.get("high"))
            .low(priceData.get("low"))
            .close(priceData.get("close"))
            .volume(generateVolume())
            .priceDate(LocalDate.now())
            .build();
        
        stockPriceRepository.save(newPrice);
        
        // Update company current price
        company.setCurrentPrice(priceData.get("close"));
        companyRepository.save(company);
        
        log.info("Generated price for {}: {} -> {}", company.getSymbol(), prevClose, priceData.get("close"));
    }
    
    private Map<String, BigDecimal> generateOHLCV(BigDecimal previousClose) {
        // Random walk with drift: P_t = P_{t-1} * exp(mu + sigma * Z)
        double drift = MEAN_RETURN.doubleValue();
        double volatility = DAILY_VOLATILITY.doubleValue();
        double randomNoise = random.nextGaussian();
        
        double returnValue = drift + (volatility * randomNoise);
        double multiplier = Math.exp(returnValue);
        
        BigDecimal close = previousClose.multiply(new BigDecimal(multiplier))
            .setScale(2, RoundingMode.HALF_UP);
        
        // Intraday high/low relative to open/close
        double intraVol = volatility * 1.5;
        BigDecimal open = previousClose;
        BigDecimal high = close.max(open)
            .multiply(new BigDecimal(1 + Math.abs(random.nextGaussian() * intraVol)))
            .setScale(2, RoundingMode.HALF_UP);
        BigDecimal low = close.min(open)
            .multiply(new BigDecimal(1 - Math.abs(random.nextGaussian() * intraVol)))
            .setScale(2, RoundingMode.HALF_UP);
        
        return Map.of(
            "open", open,
            "high", high,
            "low", low,
            "close", close
        );
    }
    
    private Long generateVolume() {
        // Daily volume between 100k and 10M shares
        return 100_000L + (long) (random.nextDouble() * 9_900_000L);
    }
    
    private void updateLiveQuote(Company company) {
        Optional<LiveQuote> existingQuote = liveQuoteRepository.findByCompanyId(company.getId());
        
        BigDecimal bid = company.getCurrentPrice().multiply(new BigDecimal("0.99"))
            .setScale(2, RoundingMode.HALF_UP);
        BigDecimal ask = company.getCurrentPrice().multiply(new BigDecimal("1.01"))
            .setScale(2, RoundingMode.HALF_UP);
        
        LiveQuote quote = existingQuote.orElse(LiveQuote.builder()
            .company(company)
            .build());
        
        quote.setBid(bid);
        quote.setAsk(ask);
        quote.setLastPrice(company.getCurrentPrice());
        quote.setVolume(generateVolume());
        quote.setChange(new BigDecimal("0.5")); // ±0.5% change
        quote.setChangePercent(new BigDecimal("0.5"));
        quote.setLastUpdate(LocalDateTime.now());
        
        liveQuoteRepository.save(quote);
    }
}
