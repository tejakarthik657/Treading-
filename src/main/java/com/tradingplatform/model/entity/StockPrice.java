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


import com.tradingplatform.model.enums.PriceDataQuality;
import com.tradingplatform.model.enums.Timeframe;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "stock_prices",
    indexes = {
        @Index(name = "idx_stock_price_company", columnList = "company_id"),
        @Index(name = "idx_stock_price_timestamp", columnList = "timestamp"),
        @Index(name = "idx_stock_price_timeframe", columnList = "timeframe"),
        @Index(name = "idx_stock_price_quality", columnList = "data_quality"),
        @Index(name = "idx_stock_price_company_timestamp_tf", columnList = "company_id, timestamp, timeframe")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_stock_price_company_timestamp_tf", columnNames = {"company_id", "timestamp", "timeframe"})
    }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockPrice {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private Timeframe timeframe = Timeframe.ONE_DAY;
    
    // OHLCV Data
    @Column(name = "open_price", precision = 19, scale = 4, nullable = false)
    private BigDecimal openPrice;
    
    @Column(name = "high_price", precision = 19, scale = 4, nullable = false)
    private BigDecimal highPrice;
    
    @Column(name = "low_price", precision = 19, scale = 4, nullable = false)
    private BigDecimal lowPrice;
    
    @Column(name = "close_price", precision = 19, scale = 4, nullable = false)
    private BigDecimal closePrice;
    
    @Column(name = "volume", precision = 19, scale = 0, nullable = false)
    @Builder.Default
    private Long volume = 0L;
    
    @Column(name = "adjusted_close", precision = 19, scale = 4)
    private BigDecimal adjustedClose;
    
    // Technical Indicators - Trend
    @Column(name = "sma_20", precision = 19, scale = 4)
    private BigDecimal sma20;
    
    @Column(name = "sma_50", precision = 19, scale = 4)
    private BigDecimal sma50;
    
    @Column(name = "sma_200", precision = 19, scale = 4)
    private BigDecimal sma200;
    
    @Column(name = "ema_12", precision = 19, scale = 4)
    private BigDecimal ema12;
    
    @Column(name = "ema_26", precision = 19, scale = 4)
    private BigDecimal ema26;
    
    // Technical Indicators - Momentum
    @Column(name = "rsi_14", precision = 5, scale = 2)
    private BigDecimal rsi14;
    
    @Column(name = "macd_line", precision = 19, scale = 4)
    private BigDecimal macdLine;
    
    @Column(name = "macd_signal", precision = 19, scale = 4)
    private BigDecimal macdSignal;
    
    @Column(name = "macd_histogram", precision = 19, scale = 4)
    private BigDecimal macdHistogram;
    
    // Technical Indicators - Volatility
    @Column(name = "bb_upper", precision = 19, scale = 4)
    private BigDecimal bbUpper;
    
    @Column(name = "bb_middle", precision = 19, scale = 4)
    private BigDecimal bbMiddle;
    
    @Column(name = "bb_lower", precision = 19, scale = 4)
    private BigDecimal bbLower;
    
    @Column(name = "atr_14", precision = 19, scale = 4)
    private BigDecimal atr14;
    
    // Technical Indicators - Volume
    @Column(name = "obv", precision = 19, scale = 0)
    private Long obv;
    
    @Column(name = "vwap", precision = 19, scale = 4)
    private BigDecimal vwap;
    
    // Data Quality & Source
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PriceDataQuality dataQuality = PriceDataQuality.REAL_TIME;
    
    @Column(name = "data_source", length = 50)
    private String dataSource;
    
    // Audit Fields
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
    public boolean hasValidOHLC() {
        return openPrice != null && highPrice != null && lowPrice != null && closePrice != null &&
               highPrice.compareTo(lowPrice) >= 0 &&
               highPrice.compareTo(openPrice) >= 0 && highPrice.compareTo(closePrice) >= 0 &&
               lowPrice.compareTo(openPrice) <= 0 && lowPrice.compareTo(closePrice) <= 0;
    }
    
    public BigDecimal getDailyChange() {
        if (closePrice == null || openPrice == null) return BigDecimal.ZERO;
        return closePrice.subtract(openPrice);
    }
    
    public BigDecimal getDailyChangePercent() {
        if (openPrice == null || openPrice.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return getDailyChange()
            .divide(openPrice, 4, java.math.RoundingMode.HALF_UP)
            .multiply(new BigDecimal("100"));
    }
}
