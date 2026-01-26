package com.tradingplatform.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_metrics", indexes = {
    @Index(name = "idx_user_metric_date", columnList = "user_id,metric_date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserMetrics {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "metric_date", nullable = false)
    private LocalDate metricDate;
    
    @Column(name = "total_trades")
    private Long totalTrades;
    
    @Column(name = "winning_trades")
    private Long winningTrades;
    
    @Column(name = "losing_trades")
    private Long losingTrades;
    
    @Column(name = "win_rate_percent", precision = 10, scale = 2)
    private BigDecimal winRatePercent;
    
    @Column(name = "total_profit_loss", precision = 19, scale = 2)
    private BigDecimal totalProfitLoss;
    
    @Column(name = "daily_profit_loss", precision = 19, scale = 2)
    private BigDecimal dailyProfitLoss;
    
    @Column(name = "average_trade_return", precision = 10, scale = 2)
    private BigDecimal averageTradeReturn;
    
    @Column(name = "largest_win", precision = 19, scale = 2)
    private BigDecimal largestWin;
    
    @Column(name = "largest_loss", precision = 19, scale = 2)
    private BigDecimal largestLoss;
    
    @Column(name = "sharpe_ratio", precision = 10, scale = 2)
    private BigDecimal sharpeRatio;
    
    @Column(name = "max_drawdown_percent", precision = 10, scale = 2)
    private BigDecimal maxDrawdownPercent;
    
    @Column(name = "portfolio_value", precision = 19, scale = 2)
    private BigDecimal portfolioValue;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
