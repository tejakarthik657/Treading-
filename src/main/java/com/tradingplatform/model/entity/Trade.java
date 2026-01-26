package com.tradingplatform.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "trades", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_company_id", columnList = "company_id"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Trade {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    
    @Column(name = "quantity", precision = 19, scale = 4, nullable = false)
    private BigDecimal quantity;
    
    @Column(name = "entry_price", precision = 19, scale = 4, nullable = false)
    private BigDecimal entryPrice;
    
    @Column(name = "exit_price", precision = 19, scale = 4)
    private BigDecimal exitPrice;
    
    @Column(name = "profit_loss", precision = 19, scale = 2)
    private BigDecimal profitLoss;
    
    @Column(name = "profit_loss_percent", precision = 10, scale = 2)
    private BigDecimal profitLossPercent;
    
    @Column(name = "commission", precision = 19, scale = 2)
    private BigDecimal commission;
    
    @Column(name = "entry_order_id")
    private Long entryOrderId;
    
    @Column(name = "exit_order_id")
    private Long exitOrderId;
    
    @Column(name = "is_open", columnDefinition = "boolean default true")
    private Boolean isOpen;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Column(name = "closed_at")
    private LocalDateTime closedAt;
    
    @Column(name = "strategy_used", length = 255)
    private String strategyUsed;
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
