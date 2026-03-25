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

// =====================================================
// 2. EMA CROSSOVER STRATEGY
// =====================================================
@Component
public class EmaCrossoverStrategy implements TradingStrategy {
    
    private static final int FAST_PERIOD = 12;
    private static final int SLOW_PERIOD = 26;
    
    @Override
    public TradingSignal generateSignal(Company company, List<StockPrice> historicalData) {
        if (historicalData.size() < SLOW_PERIOD) {
            return null;
        }
        
        List<BigDecimal> closePrices = historicalData.stream()
                .map(StockPrice::getClose)
                .collect(Collectors.toList());
        
        BigDecimal ema12 = TechnicalIndicators.EMA(closePrices, FAST_PERIOD);
        BigDecimal ema26 = TechnicalIndicators.EMA(closePrices, SLOW_PERIOD);
        
        if (ema12 == null || ema26 == null) {
            return null;
        }
        
        BigDecimal currentPrice = closePrices.get(closePrices.size() - 1);
        
        if (ema12.compareTo(ema26) > 0) {
            return TradingSignal.builder()
                    .company(company)
                    .signalType(SignalType.BUY)
                    .strength(SignalStrength.MODERATE)
                    .confidence(BigDecimal.valueOf(70))
                    .entryPrice(currentPrice)
                    .targetPrice(currentPrice.multiply(BigDecimal.valueOf(1.04)))
                    .stopLoss(currentPrice.multiply(BigDecimal.valueOf(0.98)))
                    .reasoning(String.format("EMA12 ($%.2f) crossed above EMA26 ($%.2f). Fast-reacting bullish signal.",
                            ema12, ema26))
                    .build();
        } else if (ema12.compareTo(ema26) < 0) {
            return TradingSignal.builder()
                    .company(company)
                    .signalType(SignalType.SELL)
                    .strength(SignalStrength.MODERATE)
                    .confidence(BigDecimal.valueOf(70))
                    .entryPrice(currentPrice)
                    .targetPrice(currentPrice.multiply(BigDecimal.valueOf(0.96)))
                    .stopLoss(currentPrice.multiply(BigDecimal.valueOf(1.02)))
                    .reasoning(String.format("EMA12 ($%.2f) crossed below EMA26 ($%.2f). Bearish signal.",
                            ema12, ema26))
                    .build();
        }
        
        return null;
    }
    
    @Override
    public String getStrategyName() {
        return "EMA Crossover";
    }
    
    @Override
    public String getStrategyCode() {
        return "EMA_CROSSOVER";
    }
}
