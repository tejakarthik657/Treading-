package com.tradingplatform.algorithm.strategies;

import com.tradingplatform.algorithm.TradingStrategy;
import com.tradingplatform.algorithm.indicators.TechnicalIndicators;
import com.tradingplatform.model.dto.response.SignalResponse;
import com.tradingplatform.model.enums.SignalType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class SmaCrossoverStrategy implements TradingStrategy {
    
    private int shortPeriod = 20;
    private int longPeriod = 50;
    
    @Override
    public String getName() {
        return "SMA Crossover Strategy";
    }
    
    @Override
    public String getDescription() {
        return "Simple Moving Average crossover strategy - BUY on golden cross, SELL on death cross";
    }
    
    @Override
    public SignalResponse generateSignal(List<BigDecimal> prices, List<Long> volumes, BigDecimal currentPrice) {
        if (!validate(prices)) return null;
        
        BigDecimal shortSMA = TechnicalIndicators.sma(prices, shortPeriod);
        BigDecimal longSMA = TechnicalIndicators.sma(prices, longPeriod);
        BigDecimal prevShortSMA = TechnicalIndicators.sma(prices.subList(0, prices.size() - 1), shortPeriod);
        BigDecimal prevLongSMA = TechnicalIndicators.sma(prices.subList(0, prices.size() - 1), longPeriod);
        
        SignalType signalType = SignalType.HOLD;
        BigDecimal strength = BigDecimal.ZERO;
        
        // Golden Cross
        if (prevShortSMA.compareTo(prevLongSMA) <= 0 && shortSMA.compareTo(longSMA) > 0) {
            signalType = SignalType.STRONG_BUY;
            strength = shortSMA.subtract(longSMA).divide(longSMA, 4, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal(100));
        }
        // Death Cross
        else if (prevShortSMA.compareTo(prevLongSMA) >= 0 && shortSMA.compareTo(longSMA) < 0) {
            signalType = SignalType.STRONG_SELL;
            strength = longSMA.subtract(shortSMA).divide(longSMA, 4, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal(100));
        }
        
        return SignalResponse.builder()
            .signalType(signalType)
            .signalStrength(strength)
            .confidenceScore(new BigDecimal("0.85"))
            .priceAtSignal(currentPrice)
            .targetPrice(currentPrice.multiply(new BigDecimal("1.05")))
            .stopLossPrice(currentPrice.multiply(new BigDecimal("0.97")))
            .timeframe("Daily")
            .createdAt(LocalDateTime.now())
            .build();
    }
    
    @Override
    public void initialize(Map<String, Object> parameters) {
        if (parameters.containsKey("shortPeriod")) {
            shortPeriod = ((Number) parameters.get("shortPeriod")).intValue();
        }
        if (parameters.containsKey("longPeriod")) {
            longPeriod = ((Number) parameters.get("longPeriod")).intValue();
        }
    }
    
    @Override
    public boolean validate(List<BigDecimal> prices) {
        return prices != null && prices.size() >= longPeriod + 1;
    }
}
