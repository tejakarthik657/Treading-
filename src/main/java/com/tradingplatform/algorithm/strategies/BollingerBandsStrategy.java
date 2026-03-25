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
// 5. BOLLINGER BANDS REVERSION
// =====================================================
@Component
public class BollingerBandsStrategy implements TradingStrategy {
    
    @Override
    public TradingSignal generateSignal(Company company, List<StockPrice> historicalData) {
        if (historicalData.size() < 20) {
            return null;
        }
        
        List<BigDecimal> closePrices = historicalData.stream()
                .map(StockPrice::getClose)
                .collect(Collectors.toList());
        
        BigDecimal[] bands = TechnicalIndicators.BollingerBands(closePrices, 20, 2.0);
        if (bands == null) {
            return null;
        }
        
        BigDecimal upperBand = bands[0];
        BigDecimal middleBand = bands[1];
        BigDecimal lowerBand = bands[2];
        BigDecimal currentPrice = closePrices.get(closePrices.size() - 1);
        
        // Price below lower band: Oversold, BUY
        if (currentPrice.compareTo(lowerBand) < 0) {
            return TradingSignal.builder()
                    .company(company)
                    .signalType(SignalType.BUY)
                    .strength(SignalStrength.MODERATE)
                    .confidence(BigDecimal.valueOf(68))
                    .entryPrice(currentPrice)
                    .targetPrice(middleBand)
                    .stopLoss(currentPrice.multiply(BigDecimal.valueOf(0.97)))
                    .reasoning(String.format("Price ($%.2f) broke below lower Bollinger Band ($%.2f). " +
                            "Mean reversion expected toward middle band ($%.2f).",
                            currentPrice, lowerBand, middleBand))
                    .build();
        }
        
        // Price above upper band: Overbought, SELL
        if (currentPrice.compareTo(upperBand) > 0) {
            return TradingSignal.builder()
                    .company(company)
                    .signalType(SignalType.SELL)
                    .strength(SignalStrength.MODERATE)
                    .confidence(BigDecimal.valueOf(68))
                    .entryPrice(currentPrice)
                    .targetPrice(middleBand)
                    .stopLoss(currentPrice.multiply(BigDecimal.valueOf(1.03)))
                    .reasoning(String.format("Price ($%.2f) broke above upper Bollinger Band ($%.2f). " +
                            "Mean reversion expected toward middle band ($%.2f).",
                            currentPrice, upperBand, middleBand))
                    .build();
        }
        
        return null;
    }
    
    @Override
    public String getStrategyName() {
        return "Bollinger Bands Reversion";
    }
    
    @Override
    public String getStrategyCode() {
        return "BOLLINGER_REVERSION";
    }
}
