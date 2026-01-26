package com.tradingplatform.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_prices", indexes = {
    @Index(name = "idx_company_date", columnList = "company_id,price_date"),
    @Index(name = "idx_price_date", columnList = "price_date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockPrice {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    
    @Column(name = "price_date", nullable = false)
    private LocalDate priceDate;
    
    @Column(name = "open_price", precision = 19, scale = 4, nullable = false)
    private BigDecimal openPrice;
    
    @Column(name = "high_price", precision = 19, scale = 4, nullable = false)
    private BigDecimal highPrice;
    
    @Column(name = "low_price", precision = 19, scale = 4, nullable = false)
    private BigDecimal lowPrice;
    
    @Column(name = "close_price", precision = 19, scale = 4, nullable = false)
    private BigDecimal closePrice;
    
    @Column(name = "volume", precision = 19, scale = 0)
    private Long volume;
    
    @Column(name = "adjusted_close", precision = 19, scale = 4)
    private BigDecimal adjustedClose;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
