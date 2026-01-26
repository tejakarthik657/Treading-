package com.tradingplatform.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import com.tradingplatform.model.enums.SignalType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "trading_signals", indexes = {
    @Index(name = "idx_algorithm_id", columnList = "algorithm_id"),
    @Index(name = "idx_company_id", columnList = "company_id"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TradingSignal {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "algorithm_id", nullable = false)
    private TradingAlgorithm algorithm;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SignalType signalType;
    
    @Column(name = "signal_strength", precision = 10, scale = 2)
    private BigDecimal signalStrength;
    
    @Column(name = "confidence_score", precision = 10, scale = 2)
    private BigDecimal confidenceScore;
    
    @Column(name = "price_at_signal", precision = 19, scale = 4)
    private BigDecimal priceAtSignal;
    
    @Column(name = "target_price", precision = 19, scale = 4)
    private BigDecimal targetPrice;
    
    @Column(name = "stop_loss_price", precision = 19, scale = 4)
    private BigDecimal stopLossPrice;
    
    @Column(name = "expected_return_percent", precision = 10, scale = 2)
    private BigDecimal expectedReturnPercent;
    
    @Column(name = "timeframe", length = 50)
    private String timeframe;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "is_acted_upon", columnDefinition = "boolean default false")
    private Boolean isActedUpon;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
