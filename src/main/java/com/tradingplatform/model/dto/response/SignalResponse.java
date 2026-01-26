package com.tradingplatform.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.tradingplatform.model.enums.SignalType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SignalResponse {
    
    private Long id;
    
    private String algorithmName;
    
    private Long companyId;
    
    private String symbol;
    
    private SignalType signalType;
    
    private BigDecimal signalStrength;
    
    private BigDecimal confidenceScore;
    
    private BigDecimal priceAtSignal;
    
    private BigDecimal targetPrice;
    
    private BigDecimal stopLossPrice;
    
    private BigDecimal expectedReturnPercent;
    
    private String timeframe;
    
    private String description;
    
    private LocalDateTime createdAt;
}
