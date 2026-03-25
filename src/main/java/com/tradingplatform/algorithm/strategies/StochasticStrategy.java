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
import com.tradingplatform.model.dto.response.SignalResponse;
import com.tradingplatform.model.enums.SignalType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class StochasticStrategy implements TradingStrategy {
    
    private int kPeriod = 14;
    private int dPeriod = 3;
    private BigDecimal oversoldLevel = new BigDecimal("20");
    private BigDecimal overboughtLevel = new BigDecimal("80");
    
    @Override
    public String getName() {
        return "Stochastic Oscillator Strategy";
    }
    
    @Override
    public String getDescription() {
        return "Stochastic Oscillator - BUY on oversold (K<20), SELL on overbought (K>80)";
    }
    
    @Override
    public SignalResponse generateSignal(List<BigDecimal> prices, List<Long> volumes, BigDecimal currentPrice) {
        if (!validate(prices)) return null;
        
        BigDecimal[] stochastic = TechnicalIndicators.stochastic(prices, kPeriod, dPeriod);
        BigDecimal kLine = stochastic[0];
        BigDecimal dLine = stochastic[1];
        
        SignalType signalType = SignalType.HOLD;
        BigDecimal strength = BigDecimal.ZERO;
        
        // Oversold crossover
        if (kLine.compareTo(oversoldLevel) < 0 && kLine.compareTo(dLine) > 0) {
            signalType = SignalType.BUY;
            strength = oversoldLevel.subtract(kLine).divide(oversoldLevel, 4, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal(100));
        }
        // Overbought crossover
        else if (kLine.compareTo(overboughtLevel) > 0 && kLine.compareTo(dLine) < 0) {
            signalType = SignalType.SELL;
            strength = kLine.subtract(overboughtLevel).divide(new BigDecimal("20"), 4, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal(100));
        }
        
        return SignalResponse.builder()
            .signalType(signalType)
            .signalStrength(strength)
            .confidenceScore(new BigDecimal("0.72"))
            .priceAtSignal(currentPrice)
            .targetPrice(currentPrice.multiply(new BigDecimal("1.03")))
            .stopLossPrice(currentPrice.multiply(new BigDecimal("0.99")))
            .timeframe("1H")
            .createdAt(LocalDateTime.now())
            .build();
    }
    
    @Override
    public void initialize(Map<String, Object> parameters) {
        if (parameters.containsKey("kPeriod")) {
            kPeriod = ((Number) parameters.get("kPeriod")).intValue();
        }
        if (parameters.containsKey("dPeriod")) {
            dPeriod = ((Number) parameters.get("dPeriod")).intValue();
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
        return prices != null && prices.size() >= kPeriod + dPeriod;
    }
}
