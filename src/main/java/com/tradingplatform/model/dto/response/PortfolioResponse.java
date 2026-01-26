package com.tradingplatform.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PortfolioResponse {
    
    private BigDecimal totalValue;
    
    private BigDecimal cashBalance;
    
    private BigDecimal stocksValue;
    
    private BigDecimal totalProfitLoss;
    
    private BigDecimal totalProfitLossPercent;
    
    private BigDecimal dividendEarned;
    
    private Integer numberOfHoldings;
    
    private List<HoldingResponse> holdings;
    
    private LocalDateTime lastUpdated;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class HoldingResponse {
        private Long id;
        private Long companyId;
        private String symbol;
        private String companyName;
        private BigDecimal quantity;
        private BigDecimal currentPrice;
        private BigDecimal totalValue;
        private BigDecimal profitLoss;
        private BigDecimal profitLossPercent;
    }
}
