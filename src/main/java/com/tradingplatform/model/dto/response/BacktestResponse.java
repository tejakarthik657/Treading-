package com.tradingplatform.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BacktestResponse {
    
    private Long algorithmId;
    
    private String algorithmName;
    
    private Long companyId;
    
    private String symbol;
    
    private BigDecimal initialCapital;
    
    private BigDecimal finalValue;
    
    private BigDecimal totalReturn;
    
    private BigDecimal totalReturnPercent;
    
    private BigDecimal sharpeRatio;
    
    private BigDecimal maxDrawdown;
    
    private BigDecimal winRate;
    
    private Long totalTrades;
    
    private Long winningTrades;
    
    private Long losingTrades;
    
    private List<TradeResultDTO> tradeResults;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TradeResultDTO {
        private Long tradeId;
        private BigDecimal entryPrice;
        private BigDecimal exitPrice;
        private BigDecimal profitLoss;
    }
}
