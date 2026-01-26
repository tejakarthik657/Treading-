package com.tradingplatform.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "portfolio_snapshots", indexes = {
    @Index(name = "idx_user_date", columnList = "user_id,snapshot_date"),
    @Index(name = "idx_snapshot_date", columnList = "snapshot_date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PortfolioSnapshot {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "snapshot_date", nullable = false)
    private LocalDateTime snapshotDate;
    
    @Column(name = "total_value", precision = 19, scale = 2, nullable = false)
    private BigDecimal totalValue;
    
    @Column(name = "cash_balance", precision = 19, scale = 2)
    private BigDecimal cashBalance;
    
    @Column(name = "stocks_value", precision = 19, scale = 2)
    private BigDecimal stocksValue;
    
    @Column(name = "total_profit_loss", precision = 19, scale = 2)
    private BigDecimal totalProfitLoss;
    
    @Column(name = "total_profit_loss_percent", precision = 10, scale = 2)
    private BigDecimal totalProfitLossPercent;
    
    @Column(name = "dividend_earned", precision = 19, scale = 2)
    private BigDecimal dividendEarned;
    
    @Column(name = "number_of_holdings")
    private Integer numberOfHoldings;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
