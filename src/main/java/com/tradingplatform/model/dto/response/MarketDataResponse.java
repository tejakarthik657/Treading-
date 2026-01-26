package com.tradingplatform.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarketDataResponse {
    
    private Long companyId;
    
    private String symbol;
    
    private String companyName;
    
    private BigDecimal currentPrice;
    
    private BigDecimal bidPrice;
    
    private BigDecimal askPrice;
    
    private Long bidVolume;
    
    private Long askVolume;
    
    private BigDecimal changeAmount;
    
    private BigDecimal changePercent;
    
    private BigDecimal dayHigh;
    
    private BigDecimal dayLow;
    
    private Long volume;
}
