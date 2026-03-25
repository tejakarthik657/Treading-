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

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
    name = "live_quotes",
    indexes = {
        @Index(name = "idx_live_quote_company", columnList = "company_id"),
        @Index(name = "idx_live_quote_updated_at", columnList = "updated_at"),
        @Index(name = "idx_live_quote_company_updated", columnList = "company_id, updated_at")
    }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiveQuote {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    
    @Column(name = "current_price", precision = 19, scale = 4, nullable = false)
    private BigDecimal currentPrice;
    
    @Column(name = "bid_price", precision = 19, scale = 4, nullable = false)
    private BigDecimal bidPrice;
    
    @Column(name = "ask_price", precision = 19, scale = 4, nullable = false)
    private BigDecimal askPrice;
    
    @Column(name = "bid_volume", precision = 19, scale = 0)
    @Builder.Default
    private Long bidVolume = 0L;
    
    @Column(name = "ask_volume", precision = 19, scale = 0)
    @Builder.Default
    private Long askVolume = 0L;
    
    @Column(name = "volume", precision = 19, scale = 0)
    @Builder.Default
    private Long volume = 0L;
    
    @Column(name = "previous_close", precision = 19, scale = 4)
    private BigDecimal previousClose;
    
    @Column(name = "change_amount", precision = 19, scale = 4)
    private BigDecimal changeAmount;
    
    @Column(name = "change_percent", precision = 10, scale = 2)
    private BigDecimal changePercent;
    
    @Column(name = "day_high", precision = 19, scale = 4)
    private BigDecimal dayHigh;
    
    @Column(name = "day_low", precision = 19, scale = 4)
    private BigDecimal dayLow;
    
    @Column(name = "spread", precision = 19, scale = 4)
    private BigDecimal spread;
    
    @Column(name = "spread_percent", precision = 10, scale = 4)
    private BigDecimal spreadPercent;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Version
    @Column(name = "version")
    @Builder.Default
    private Long version = 0L;
    
    // Helper Methods
    public BigDecimal calculateSpread() {
        if (askPrice == null || bidPrice == null) return BigDecimal.ZERO;
        return askPrice.subtract(bidPrice);
    }
    
    public BigDecimal calculateSpreadPercent() {
        if (currentPrice == null || currentPrice.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return calculateSpread()
            .divide(currentPrice, 4, java.math.RoundingMode.HALF_UP)
            .multiply(new BigDecimal("100"));
    }
}
