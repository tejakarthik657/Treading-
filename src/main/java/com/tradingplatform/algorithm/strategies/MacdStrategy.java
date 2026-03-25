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
// 4. MACD STRATEGY
// =====================================================
@Component
public class MacdStrategy implements TradingStrategy {
    
    @Override
    public TradingSignal generateSignal(Company company, List<StockPrice> historicalData) {
        if (historicalData.size() < 26) {
            return null;
        }
        
        List<BigDecimal> closePrices = historicalData.stream()
                .map(StockPrice::getClose)
                .collect(Collectors.toList());
        
        BigDecimal[] macd = TechnicalIndicators.MACD(closePrices, 12, 26, 9);
        if (macd == null) {
            return null;
        }
        
        BigDecimal macdLine = macd[0];
        BigDecimal signalLine = macd[1];
        BigDecimal currentPrice = closePrices.get(closePrices.size() - 1);
        
        // MACD crosses above signal line: BUY
        if (macdLine.compareTo(signalLine) > 0 && macdLine.compareTo(BigDecimal.ZERO) > 0) {
            return TradingSignal.builder()
                    .company(company)
                    .signalType(SignalType.BUY)
                    .strength(SignalStrength.MODERATE)
                    .confidence(BigDecimal.valueOf(72))
                    .entryPrice(currentPrice)
                    .targetPrice(currentPrice.multiply(BigDecimal.valueOf(1.05)))
                    .stopLoss(currentPrice.multiply(BigDecimal.valueOf(0.98)))
                    .reasoning(String.format("MACD (%.4f) crossed above signal line (%.4f). Bullish momentum.",
                            macdLine, signalLine))
                    .build();
        }
        
        // MACD crosses below signal line: SELL
        if (macdLine.compareTo(signalLine) < 0 && macdLine.compareTo(BigDecimal.ZERO) < 0) {
            return TradingSignal.builder()
                    .company(company)
                    .signalType(SignalType.SELL)
                    .strength(SignalStrength.MODERATE)
                    .confidence(BigDecimal.valueOf(72))
                    .entryPrice(currentPrice)
                    .targetPrice(currentPrice.multiply(BigDecimal.valueOf(0.95)))
                    .stopLoss(currentPrice.multiply(BigDecimal.valueOf(1.02)))
                    .reasoning(String.format("MACD (%.4f) crossed below signal line (%.4f). Bearish momentum.",
                            macdLine, signalLine))
                    .build();
        }
        
        return null;
    }
    
    @Override
    public String getStrategyName() {
        return "MACD Signal";
    }
    
    @Override
    public String getStrategyCode() {
        return "MACD_SIGNAL";
    }
}
