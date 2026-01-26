package com.tradingplatform.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import com.tradingplatform.model.enums.AlgorithmCategory;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Entity
@Table(name = "trading_algorithms")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TradingAlgorithm {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 255)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlgorithmCategory category;
    
    @Column(name = "author", length = 255)
    private String author;
    
    @Type(JsonType.class)
    @Column(name = "parameters", columnDefinition = "jsonb")
    private Map<String, Object> parameters;
    
    @Column(name = "min_volatility", precision = 10, scale = 2)
    private BigDecimal minVolatility;
    
    @Column(name = "max_volatility", precision = 10, scale = 2)
    private BigDecimal maxVolatility;
    
    @Column(name = "win_rate_percent", precision = 10, scale = 2)
    private BigDecimal winRatePercent;
    
    @Column(name = "average_return_percent", precision = 10, scale = 2)
    private BigDecimal averageReturnPercent;
    
    @Column(name = "max_drawdown_percent", precision = 10, scale = 2)
    private BigDecimal maxDrawdownPercent;
    
    @Column(name = "sharpe_ratio", precision = 10, scale = 2)
    private BigDecimal sharpeRatio;
    
    @Column(name = "is_active", columnDefinition = "boolean default true")
    private Boolean isActive;
    
    @Column(name = "is_public", columnDefinition = "boolean default false")
    private Boolean isPublic;
    
    @Column(name = "version")
    private Integer version;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "algorithm", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<TradingSignal> signals = new HashSet<>();
    
    @OneToMany(mappedBy = "algorithm", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<UserAlgorithmSubscription> subscriptions = new HashSet<>();
}
