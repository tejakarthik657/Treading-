package com.tradingplatform.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.tradingplatform.model.enums.OrderStatus;
import com.tradingplatform.model.enums.OrderType;
import com.tradingplatform.model.enums.OrderSide;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {
    
    private Long id;
    
    private Long companyId;
    
    private String symbol;
    
    private OrderType orderType;
    
    private OrderSide side;
    
    private OrderStatus status;
    
    private BigDecimal quantity;
    
    private BigDecimal filledQuantity;
    
    private BigDecimal limitPrice;
    
    private BigDecimal stopPrice;
    
    private BigDecimal averageFillPrice;
    
    private BigDecimal commission;
    
    private BigDecimal totalValue;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime executedAt;
}
