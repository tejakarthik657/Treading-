package com.tradingplatform.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import com.tradingplatform.model.enums.OrderType;
import com.tradingplatform.model.enums.OrderSide;
import com.tradingplatform.model.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_company_id", columnList = "company_id"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderType orderType;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderSide side;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;
    
    @Column(name = "quantity", precision = 19, scale = 4, nullable = false)
    private BigDecimal quantity;
    
    @Column(name = "limit_price", precision = 19, scale = 4)
    private BigDecimal limitPrice;
    
    @Column(name = "stop_price", precision = 19, scale = 4)
    private BigDecimal stopPrice;
    
    @Column(name = "filled_quantity", precision = 19, scale = 4, columnDefinition = "DECIMAL(19, 4) default 0")
    private BigDecimal filledQuantity;
    
    @Column(name = "average_fill_price", precision = 19, scale = 4)
    private BigDecimal averageFillPrice;
    
    @Column(name = "commission", precision = 19, scale = 2)
    private BigDecimal commission;
    
    @Column(name = "total_value", precision = 19, scale = 2)
    private BigDecimal totalValue;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Column(name = "executed_at")
    private LocalDateTime executedAt;
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
