package com.tradingplatform.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "live_quotes", indexes = {
    @Index(name = "idx_company_id", columnList = "company_id"),
    @Index(name = "idx_updated_at", columnList = "updated_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LiveQuote {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    
    @Column(name = "current_price", precision = 19, scale = 4, nullable = false)
    private BigDecimal currentPrice;
    
    @Column(name = "bid_price", precision = 19, scale = 4)
    private BigDecimal bidPrice;
    
    @Column(name = "ask_price", precision = 19, scale = 4)
    private BigDecimal askPrice;
    
    @Column(name = "bid_volume", precision = 19, scale = 0)
    private Long bidVolume;
    
    @Column(name = "ask_volume", precision = 19, scale = 0)
    private Long askVolume;
    
    @Column(name = "volume", precision = 19, scale = 0)
    private Long volume;
    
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
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
