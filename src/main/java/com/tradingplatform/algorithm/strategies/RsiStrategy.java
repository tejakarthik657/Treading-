package com.tradingplatform.algorithm.strategies;

import com.tradingplatform.algorithm.TradingStrategy;
import com.tradingplatform.algorithm.indicators.TechnicalIndicators;
import com.tradingplatform.model.dto.response.SignalResponse;
import com.tradingplatform.model.enums.SignalType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class RsiStrategy implements TradingStrategy {
    
    private int period = 14;
    private BigDecimal oversoldLevel = new BigDecimal("30");
    private BigDecimal overboughtLevel = new BigDecimal("70");
    
    @Override
    public String getName() {
        return "RSI Strategy";
    }
    
    @Override
    public String getDescription() {
        return "Relative Strength Index strategy - BUY on oversold (<30), SELL on overbought (>70)";
    }
    
    @Override
    public SignalResponse generateSignal(List<BigDecimal> prices, List<Long> volumes, BigDecimal currentPrice) {
        if (!validate(prices)) return null;
        
        BigDecimal rsi = TechnicalIndicators.rsi(prices, period);
        SignalType signalType = SignalType.HOLD;
        BigDecimal strength = BigDecimal.ZERO;
        
        if (rsi.compareTo(oversoldLevel) < 0) {
            signalType = SignalType.BUY;
            strength = oversoldLevel.subtract(rsi).divide(oversoldLevel, 4, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal(100));
        } else if (rsi.compareTo(overboughtLevel) > 0) {
            signalType = SignalType.SELL;
            strength = rsi.subtract(overboughtLevel).divide(new BigDecimal("30"), 4, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal(100));
        }
        
        BigDecimal confidence = new BigDecimal("0.75");
        if (rsi.compareTo(new BigDecimal("25")) < 0 || rsi.compareTo(new BigDecimal("75")) > 0) {
            confidence = new BigDecimal("0.90");
        }
        
        return SignalResponse.builder()
            .signalType(signalType)
            .signalStrength(strength)
            .confidenceScore(confidence)
            .priceAtSignal(currentPrice)
            .targetPrice(currentPrice.multiply(new BigDecimal("1.04")))
            .stopLossPrice(currentPrice.multiply(new BigDecimal("0.98")))
            .timeframe("4H")
            .createdAt(LocalDateTime.now())
            .build();
    }
    
    @Override
    public void initialize(Map<String, Object> parameters) {
        if (parameters.containsKey("period")) {
            period = ((Number) parameters.get("period")).intValue();
        }
        if (parameters.containsKey("oversoldLevel")) {
            oversoldLevel = new BigDecimal(parameters.get("oversoldLevel").toString());
        }
        if (parameters.containsKey("overboughtLevel")) {
            overboughtLevel = new BigDecimal(parameters.get("overboughtLevel").toString());
        }
    }
    
    @Override
    public boolean validate(List<BigDecimal> prices) {
        return prices != null && prices.size() >= period + 1;
    }
}
