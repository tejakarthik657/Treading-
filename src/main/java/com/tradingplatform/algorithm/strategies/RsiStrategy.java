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
// 3. RSI STRATEGY
// =====================================================
@Component
public class RsiStrategy implements TradingStrategy {
    
    private static final int RSI_PERIOD = 14;
    private static final BigDecimal OVERSOLD = BigDecimal.valueOf(30);
    private static final BigDecimal OVERBOUGHT = BigDecimal.valueOf(70);
    
    @Override
    public TradingSignal generateSignal(Company company, List<StockPrice> historicalData) {
        if (historicalData.size() < RSI_PERIOD + 1) {
            return null;
        }
        
        List<BigDecimal> closePrices = historicalData.stream()
                .map(StockPrice::getClose)
                .collect(Collectors.toList());
        
        BigDecimal rsi = TechnicalIndicators.RSI(closePrices, RSI_PERIOD);
        if (rsi == null) {
            return null;
        }
        
        BigDecimal currentPrice = closePrices.get(closePrices.size() - 1);
        
        // RSI < 30: Oversold, BUY signal
        if (rsi.compareTo(OVERSOLD) < 0) {
            SignalStrength strength = rsi.compareTo(BigDecimal.valueOf(20)) < 0 ?
                    SignalStrength.STRONG : SignalStrength.MODERATE;
            
            return TradingSignal.builder()
                    .company(company)
                    .signalType(SignalType.BUY)
                    .strength(strength)
                    .confidence(BigDecimal.valueOf(75))
                    .entryPrice(currentPrice)
                    .targetPrice(currentPrice.multiply(BigDecimal.valueOf(1.06)))
                    .stopLoss(currentPrice.multiply(BigDecimal.valueOf(0.97)))
                    .reasoning(String.format("RSI at %.2f indicates oversold conditions. Potential reversal upward.",
                            rsi))
                    .build();
        }
        
        // RSI > 70: Overbought, SELL signal
        if (rsi.compareTo(OVERBOUGHT) > 0) {
            SignalStrength strength = rsi.compareTo(BigDecimal.valueOf(80)) > 0 ?
                    SignalStrength.STRONG : SignalStrength.MODERATE;
            
            return TradingSignal.builder()
                    .company(company)
                    .signalType(SignalType.SELL)
                    .strength(strength)
                    .confidence(BigDecimal.valueOf(75))
                    .entryPrice(currentPrice)
                    .targetPrice(currentPrice.multiply(BigDecimal.valueOf(0.94)))
                    .stopLoss(currentPrice.multiply(BigDecimal.valueOf(1.03)))
                    .reasoning(String.format("RSI at %.2f indicates overbought conditions. Potential reversal downward.",
                            rsi))
                    .build();
        }
        
        return null;
    }
    
    @Override
    public String getStrategyName() {
        return "RSI Strategy";
    }
    
    @Override
    public String getStrategyCode() {
        return "RSI_STRATEGY";
    }
}
