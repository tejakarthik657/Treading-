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


import com.tradingplatform.model.enums.SignalType;
import com.tradingplatform.model.enums.SignalStrength;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "trading_signals", indexes = {
    @Index(name = "idx_signals_company", columnList = "company_id,generated_at"),
    @Index(name = "idx_signals_active", columnList = "is_active,generated_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradingSignal {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "algorithm_id")
    private TradingAlgorithm algorithm;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "signal_type", nullable = false)
    private SignalType signalType;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SignalStrength strength;
    
    @Column(precision = 5, scale = 2)
    private BigDecimal confidence;
    
    @Column(name = "entry_price", precision = 10, scale = 2)
    private BigDecimal entryPrice;
    
    @Column(name = "target_price", precision = 10, scale = 2)
    private BigDecimal targetPrice;
    
    @Column(name = "stop_loss", precision = 10, scale = 2)
    private BigDecimal stopLoss;
    
    @Column(columnDefinition = "TEXT")
    private String reasoning;
    
    @Column(columnDefinition = "jsonb")
    @Convert(converter = com.tradingplatform.util.MapToJsonConverter.class)
    private Map<String, Object> metadata;
    
    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;
    
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
    
    @CreationTimestamp
    @Column(name = "generated_at", updatable = false)
    private LocalDateTime generatedAt;
}
