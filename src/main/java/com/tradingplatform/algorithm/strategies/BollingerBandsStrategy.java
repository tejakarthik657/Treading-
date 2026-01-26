package com.tradingplatform.algorithm.strategies;

import com.tradingplatform.algorithm.TradingStrategy;
import com.tradingplatform.algorithm.indicators.TechnicalIndicators;
import com.tradingplatform.model.dto.response.SignalResponse;
import com.tradingplatform.model.enums.SignalType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class BollingerBandsStrategy implements TradingStrategy {
    
    private int period = 20;
    private BigDecimal stdDevMultiplier = new BigDecimal("2.0");
    
    @Override
    public String getName() {
        return "Bollinger Bands Strategy";
    }
    
    @Override
    public String getDescription() {
        return "Bollinger Bands breakout strategy - BUY on lower band break, SELL on upper band break";
    }
    
    @Override
    public SignalResponse generateSignal(List<BigDecimal> prices, List<Long> volumes, BigDecimal currentPrice) {
        if (!validate(prices)) return null;
        
        BigDecimal[] bands = TechnicalIndicators.bollingerBands(prices, period, stdDevMultiplier);
        BigDecimal upperBand = bands[0];
        BigDecimal middleBand = bands[1];
        BigDecimal lowerBand = bands[2];
        
        SignalType signalType = SignalType.HOLD;
        BigDecimal strength = BigDecimal.ZERO;
        
        // Price breaks below lower band - mean reversion BUY
        if (currentPrice.compareTo(lowerBand) < 0) {
            signalType = SignalType.BUY;
            strength = lowerBand.subtract(currentPrice).divide(middleBand, 4, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal(100));
        }
        // Price breaks above upper band - mean reversion SELL
        else if (currentPrice.compareTo(upperBand) > 0) {
            signalType = SignalType.SELL;
            strength = currentPrice.subtract(upperBand).divide(middleBand, 4, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal(100));
        }
        
        return SignalResponse.builder()
            .signalType(signalType)
            .signalStrength(strength)
            .confidenceScore(new BigDecimal("0.78"))
            .priceAtSignal(currentPrice)
            .targetPrice(middleBand)
            .stopLossPrice(currentPrice.multiply(new BigDecimal("1.02")))
            .timeframe("4H")
            .createdAt(LocalDateTime.now())
            .build();
    }
    
    @Override
    public void initialize(Map<String, Object> parameters) {
        if (parameters.containsKey("period")) {
            period = ((Number) parameters.get("period")).intValue();
        }
        if (parameters.containsKey("stdDevMultiplier")) {
            stdDevMultiplier = new BigDecimal(parameters.get("stdDevMultiplier").toString());
        }
    }
    
    @Override
    public boolean validate(List<BigDecimal> prices) {
        return prices != null && prices.size() >= period;
    }
}
