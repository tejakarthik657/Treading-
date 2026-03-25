package com.tradingplatform.algorithm.strategies;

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
import com.tradingplatform.algorithm.indicators.TechnicalIndicators;
import com.tradingplatform.model.entity.*;
import com.tradingplatform.model.enums.SignalStrength;
import com.tradingplatform.model.enums.SignalType;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class SmaCrossoverStrategy implements TradingStrategy {
    
    private static final int SHORT_PERIOD = 20;
    private static final int LONG_PERIOD = 50;
    
    @Override
    public TradingSignal generateSignal(Company company, List<StockPrice> historicalData) {
        if (historicalData.size() < LONG_PERIOD) {
            return null;
        }
        
        List<BigDecimal> closePrices = historicalData.stream()
                .map(StockPrice::getClose)
                .collect(Collectors.toList());
        
        BigDecimal sma20 = TechnicalIndicators.SMA(closePrices, SHORT_PERIOD);
        BigDecimal sma50 = TechnicalIndicators.SMA(closePrices, LONG_PERIOD);
        
        if (sma20 == null || sma50 == null) {
            return null;
        }
        
        BigDecimal currentPrice = closePrices.get(closePrices.size() - 1);
        SignalType signalType = SignalType.HOLD;
        SignalStrength strength = SignalStrength.WEAK;
        String reasoning = "";
        
        // Golden Cross: SMA20 > SMA50 = BUY
        if (sma20.compareTo(sma50) > 0) {
            signalType = SignalType.BUY;
            BigDecimal diff = sma20.subtract(sma50).abs();
            BigDecimal diffPercent = diff.divide(sma50, 4, java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            
            if (diffPercent.compareTo(BigDecimal.valueOf(2)) > 0) {
                strength = SignalStrength.STRONG;
            } else if (diffPercent.compareTo(BigDecimal.valueOf(0.5)) > 0) {
                strength = SignalStrength.MODERATE;
            }
            
            reasoning = String.format("Golden Cross detected: 20-day SMA ($%.2f) crossed above 50-day SMA ($%.2f). " +
                    "This indicates bullish momentum.", sma20, sma50);
            
        // Death Cross: SMA20 < SMA50 = SELL
        } else if (sma20.compareTo(sma50) < 0) {
            signalType = SignalType.SELL;
            BigDecimal diff = sma50.subtract(sma20).abs();
            BigDecimal diffPercent = diff.divide(sma50, 4, java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            
            if (diffPercent.compareTo(BigDecimal.valueOf(2)) > 0) {
                strength = SignalStrength.STRONG;
            } else if (diffPercent.compareTo(BigDecimal.valueOf(0.5)) > 0) {
                strength = SignalStrength.MODERATE;
            }
            
            reasoning = String.format("Death Cross detected: 20-day SMA ($%.2f) crossed below 50-day SMA ($%.2f). " +
                    "This indicates bearish momentum.", sma20, sma50);
        }
        
        if (signalType == SignalType.HOLD) {
            return null;
        }
        
        BigDecimal confidence = strength == SignalStrength.STRONG ? BigDecimal.valueOf(80) :
                               strength == SignalStrength.MODERATE ? BigDecimal.valueOf(65) :
                               BigDecimal.valueOf(45);
        
        return TradingSignal.builder()
                .company(company)
                .signalType(signalType)
                .strength(strength)
                .confidence(confidence)
                .entryPrice(currentPrice)
                .targetPrice(signalType == SignalType.BUY ? 
                        currentPrice.multiply(BigDecimal.valueOf(1.05)) : 
                        currentPrice.multiply(BigDecimal.valueOf(0.95)))
                .stopLoss(signalType == SignalType.BUY ?
                        currentPrice.multiply(BigDecimal.valueOf(0.97)) :
                        currentPrice.multiply(BigDecimal.valueOf(1.03)))
                .reasoning(reasoning)
                .build();
    }
    
    @Override
    public String getStrategyName() {
        return "SMA Crossover";
    }
    
    @Override
    public String getStrategyCode() {
        return "SMA_CROSSOVER";
    }
}
