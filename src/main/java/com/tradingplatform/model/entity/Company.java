package com.tradingplatform.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import com.tradingplatform.model.enums.CompanySector;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "companies", indexes = {
    @Index(name = "idx_symbol", columnList = "symbol", unique = true),
    @Index(name = "idx_sector", columnList = "sector")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Company {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false, length = 10)
    private String symbol;
    
    @Column(nullable = false, length = 255)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CompanySector sector;
    
    @Column(name = "market_cap", precision = 19, scale = 2)
    private BigDecimal marketCap;
    
    @Column(name = "employees")
    private Long employees;
    
    @Column(name = "founded_year")
    private Integer foundedYear;
    
    @Column(name = "headquarters", length = 255)
    private String headquarters;
    
    @Column(name = "website_url", length = 500)
    private String websiteUrl;
    
    @Column(name = "logo_url", length = 500)
    private String logoUrl;
    
    @Column(name = "ceo_name", length = 255)
    private String ceoName;
    
    @Column(name = "current_price", precision = 19, scale = 4)
    private BigDecimal currentPrice;
    
    @Column(name = "previous_close", precision = 19, scale = 4)
    private BigDecimal previousClose;
    
    @Column(name = "day_high", precision = 19, scale = 4)
    private BigDecimal dayHigh;
    
    @Column(name = "day_low", precision = 19, scale = 4)
    private BigDecimal dayLow;
    
    @Column(name = "52_week_high", precision = 19, scale = 4)
    private BigDecimal fiftyTwoWeekHigh;
    
    @Column(name = "52_week_low", precision = 19, scale = 4)
    private BigDecimal fiftyTwoWeekLow;
    
    @Column(name = "dividend_yield", precision = 10, scale = 4)
    private BigDecimal dividendYield;
    
    @Column(name = "pe_ratio", precision = 10, scale = 2)
    private BigDecimal peRatio;
    
    @Column(name = "is_active", columnDefinition = "boolean default true")
    private Boolean isActive;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<StockPrice> stockPrices = new HashSet<>();
    
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<LiveQuote> liveQuotes = new HashSet<>();
    
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<PortfolioHolding> portfolioHoldings = new HashSet<>();
    
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Order> orders = new HashSet<>();
    
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<TradingSignal> signals = new HashSet<>();
}
