package com.tradingplatform.algorithm.strategies;

import com.tradingplatform.algorithm.TradingStrategy;
import com.tradingplatform.algorithm.indicators.TechnicalIndicators;
import com.tradingplatform.model.dto.response.SignalResponse;
import com.tradingplatform.model.enums.SignalType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class MacdStrategy implements TradingStrategy {
    
    private int fastPeriod = 12;
    private int slowPeriod = 26;
    private int signalPeriod = 9;
    
    @Override
    public String getName() {
        return "MACD Strategy";
    }
    
    @Override
    public String getDescription() {
        return "MACD (Moving Average Convergence Divergence) - BUY on signal line crossover";
    }
    
    @Override
    public SignalResponse generateSignal(List<BigDecimal> prices, List<Long> volumes, BigDecimal currentPrice) {
        if (!validate(prices)) return null;
        
        BigDecimal[] macd = TechnicalIndicators.macd(prices, fastPeriod, slowPeriod, signalPeriod);
        BigDecimal macdLine = macd[0];
        BigDecimal signalLine = macd[1];
        BigDecimal histogram = macdLine.subtract(signalLine);
        
        BigDecimal[] prevMacd = TechnicalIndicators.macd(
            prices.subList(0, prices.size() - 1), fastPeriod, slowPeriod, signalPeriod
        );
        BigDecimal prevHistogram = prevMacd[0].subtract(prevMacd[1]);
        
        SignalType signalType = SignalType.HOLD;
        BigDecimal strength = BigDecimal.ZERO;
        
        // Bullish crossover
        if (prevHistogram.compareTo(BigDecimal.ZERO) <= 0 && histogram.compareTo(BigDecimal.ZERO) > 0) {
            signalType = SignalType.BUY;
            strength = histogram.abs().divide(macdLine.abs(), 4, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal(100));
        }
        // Bearish crossover
        else if (prevHistogram.compareTo(BigDecimal.ZERO) >= 0 && histogram.compareTo(BigDecimal.ZERO) < 0) {
            signalType = SignalType.SELL;
            strength = histogram.abs().divide(macdLine.abs(), 4, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal(100));
        }
        
        return SignalResponse.builder()
            .signalType(signalType)
            .signalStrength(strength)
            .confidenceScore(new BigDecimal("0.80"))
            .priceAtSignal(currentPrice)
            .targetPrice(currentPrice.multiply(new BigDecimal("1.06")))
            .stopLossPrice(currentPrice.multiply(new BigDecimal("0.96")))
            .timeframe("Daily")
            .createdAt(LocalDateTime.now())
            .build();
    }
    
    @Override
    public void initialize(Map<String, Object> parameters) {
        if (parameters.containsKey("fastPeriod")) {
            fastPeriod = ((Number) parameters.get("fastPeriod")).intValue();
        }
        if (parameters.containsKey("slowPeriod")) {
            slowPeriod = ((Number) parameters.get("slowPeriod")).intValue();
        }
        if (parameters.containsKey("signalPeriod")) {
            signalPeriod = ((Number) parameters.get("signalPeriod")).intValue();
        }
    }
    
    @Override
    public boolean validate(List<BigDecimal> prices) {
        return prices != null && prices.size() >= slowPeriod + signalPeriod;
    }
}
