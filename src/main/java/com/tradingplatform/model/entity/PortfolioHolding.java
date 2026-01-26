package com.tradingplatform.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "portfolio_holdings", indexes = {
    @Index(name = "idx_user_company", columnList = "user_id,company_id", unique = true),
    @Index(name = "idx_user_id", columnList = "user_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PortfolioHolding {
    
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
    
    @Column(name = "average_cost", precision = 19, scale = 4, nullable = false)
    private BigDecimal averageCost;
    
    @Column(name = "current_price", precision = 19, scale = 4)
    private BigDecimal currentPrice;
    
    @Column(name = "total_value", precision = 19, scale = 2)
    private BigDecimal totalValue;
    
    @Column(name = "total_cost", precision = 19, scale = 2)
    private BigDecimal totalCost;
    
    @Column(name = "profit_loss", precision = 19, scale = 2)
    private BigDecimal profitLoss;
    
    @Column(name = "profit_loss_percent", precision = 10, scale = 2)
    private BigDecimal profitLossPercent;
    
    @Column(name = "dividend_earned", precision = 19, scale = 2, columnDefinition = "DECIMAL(19, 2) default 0")
    private BigDecimal dividendEarned;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
