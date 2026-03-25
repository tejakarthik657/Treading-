package com.tradingplatform.model.entity;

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


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.tradingplatform.model.enums.OrderSide;
import com.tradingplatform.model.enums.OrderStatus;
import com.tradingplatform.model.enums.OrderType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "orders",
    indexes = {
        @Index(name = "idx_order_user", columnList = "user_id"),
        @Index(name = "idx_order_company", columnList = "company_id"),
        @Index(name = "idx_order_status", columnList = "status"),
        @Index(name = "idx_order_created_at", columnList = "created_at"),
        @Index(name = "idx_order_user_status", columnList = "user_id, status"),
        @Index(name = "idx_order_user_created", columnList = "user_id, created_at")
    }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private OrderType orderType = OrderType.MARKET;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private OrderSide side = OrderSide.BUY;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;
    
    @Column(name = "quantity", precision = 19, scale = 4, nullable = false)
    private BigDecimal quantity;
    
    @Column(name = "limit_price", precision = 19, scale = 4)
    private BigDecimal limitPrice;
    
    @Column(name = "stop_price", precision = 19, scale = 4)
    private BigDecimal stopPrice;
    
    @Column(name = "trail_percent", precision = 10, scale = 4)
    private BigDecimal trailPercent;
    
    @Column(name = "filled_quantity", precision = 19, scale = 4, nullable = false)
    @Builder.Default
    private BigDecimal filledQuantity = BigDecimal.ZERO;
    
    @Column(name = "average_fill_price", precision = 19, scale = 4)
    private BigDecimal averageFillPrice;
    
    @Column(name = "commission", precision = 19, scale = 2)
    @Builder.Default
    private BigDecimal commission = BigDecimal.ZERO;
    
    @Column(name = "total_value", precision = 19, scale = 2)
    private BigDecimal totalValue;
    
    @Column(name = "execution_strategy", length = 50)
    private String executionStrategy;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Column(name = "executed_at")
    private LocalDateTime executedAt;
    
    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    @Version
    @Column(name = "version")
    @Builder.Default
    private Long version = 0L;
    
    // Helper Methods
    public boolean isPartiallyFilled() {
        return filledQuantity.compareTo(BigDecimal.ZERO) > 0 && 
               filledQuantity.compareTo(quantity) < 0;
    }
    
    public boolean isFullyFilled() {
        return filledQuantity.compareTo(quantity) >= 0;
    }
    
    public BigDecimal getRemainingQuantity() {
        return quantity.subtract(filledQuantity);
    }
    
    public BigDecimal getFillPercentage() {
        if (quantity.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return filledQuantity
            .divide(quantity, 4, java.math.RoundingMode.HALF_UP)
            .multiply(new BigDecimal("100"));
    }
}
