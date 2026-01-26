package com.tradingplatform.algorithm;

import com.tradingplatform.model.dto.response.SignalResponse;
import java.math.BigDecimal;
import java.util.List;

public interface TradingStrategy {
    
    String getName();
    
    String getDescription();
    
    SignalResponse generateSignal(List<BigDecimal> prices, List<Long> volumes, BigDecimal currentPrice);
    
    void initialize(java.util.Map<String, Object> parameters);
    
    boolean validate(List<BigDecimal> prices);
}
