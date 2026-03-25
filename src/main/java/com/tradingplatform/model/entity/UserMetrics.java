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


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "user_metrics", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "date"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserMetrics {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false)
    private LocalDate date;
    
    // Trading Stats
    @Column(name = "trades_count")
    @Builder.Default
    private Integer tradesCount = 0;
    
    @Column(name = "profitable_trades")
    @Builder.Default
    private Integer profitableTrades = 0;
    
    @Column(name = "losing_trades")
    @Builder.Default
    private Integer losingTrades = 0;
    
    // Performance
    @Column(name = "total_pnl", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal totalPnl = BigDecimal.ZERO;
    
    @Column(name = "win_rate", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal winRate = BigDecimal.ZERO;
    
    @Column(name = "avg_profit", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal avgProfit = BigDecimal.ZERO;
    
    @Column(name = "avg_loss", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal avgLoss = BigDecimal.ZERO;
    
    @Column(name = "max_profit", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal maxProfit = BigDecimal.ZERO;
    
    @Column(name = "max_loss", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal maxLoss = BigDecimal.ZERO;
    
    // Risk Metrics
    @Column(name = "max_position_size", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal maxPositionSize = BigDecimal.ZERO;
    
    @Column(name = "avg_holding_time_minutes")
    @Builder.Default
    private Integer avgHoldingTimeMinutes = 0;
    
    // Behavior
    @Column(name = "consecutive_wins")
    @Builder.Default
    private Integer consecutiveWins = 0;
    
    @Column(name = "consecutive_losses")
    @Builder.Default
    private Integer consecutiveLosses = 0;
    
    @Column(name = "trading_score")
    @Builder.Default
    private Integer tradingScore = 100;
}
