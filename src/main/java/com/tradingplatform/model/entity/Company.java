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


import com.tradingplatform.model.enums.CompanySector;
import com.tradingplatform.model.enums.CompanyStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "companies",
    indexes = {
        @Index(name = "idx_company_symbol", columnList = "symbol"),
        @Index(name = "idx_company_sector", columnList = "sector"),
        @Index(name = "idx_company_status", columnList = "status"),
        @Index(name = "idx_company_created_at", columnList = "created_at"),
        @Index(name = "idx_company_price_updated", columnList = "price_updated_at"),
        @Index(name = "idx_symbol_sector", columnList = "symbol, sector")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_company_symbol", columnNames = "symbol")
    }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Company {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @NotBlank
    @Column(unique = true, nullable = false, length = 20)
    private String symbol;
    
    @NotBlank
    @Column(nullable = false, length = 255)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private CompanySector sector = CompanySector.TECH;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private CompanyStatus status = CompanyStatus.ACTIVE;
    
    // Company Information
    @Column(name = "headquarters", length = 255)
    private String headquarters;
    
    @Column(name = "founded_year")
    private Integer foundedYear;
    
    @Column(name = "website_url", length = 500)
    private String websiteUrl;
    
    @Column(name = "logo_url", length = 500)
    private String logoUrl;
    
    @Column(name = "ceo_name", length = 255)
    private String ceoName;
    
    @Column(name = "employees")
    private Long employees;
    
    // Financial Metrics
    @Column(name = "market_cap", precision = 19, scale = 2)
    private BigDecimal marketCap;
    
    @Column(name = "pe_ratio", precision = 10, scale = 2)
    private BigDecimal peRatio;
    
    @Column(name = "dividend_yield", precision = 10, scale = 4)
    private BigDecimal dividendYield;
    
    @Column(name = "debt_to_equity", precision = 10, scale = 4)
    private BigDecimal debtToEquity;
    
    @Column(name = "current_ratio", precision = 10, scale = 4)
    private BigDecimal currentRatio;
    
    @Column(name = "beta_coefficient", precision = 10, scale = 4)
    private BigDecimal betaCoefficient;
    
    // Price Information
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
    
    // Data Quality & Tracking
    @Column(name = "price_updated_at")
    private LocalDateTime priceUpdatedAt;
    
    @Column(name = "last_dividend_date")
    private LocalDate lastDividendDate;
    
    @Column(name = "data_source", length = 50)
    private String dataSource;
    
    // Simulation Parameters
    @Column(name = "volatility", precision = 10, scale = 4)
    @Builder.Default
    private BigDecimal volatility = new BigDecimal("0.02");
    
    @Column(name = "drift", precision = 10, scale = 4)
    @Builder.Default
    private BigDecimal drift = new BigDecimal("0.0001");
    
    // Audit Fields
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
    
    @Version
    @Column(name = "version")
    @Builder.Default
    private Long version = 0L;
    
    // Helper Methods
    public boolean isActive() {
        return status == CompanyStatus.ACTIVE && deletedAt == null;
    }
    
    public boolean isPriceStale(int minutesThreshold) {
        if (priceUpdatedAt == null) return true;
        return LocalDateTime.now().minusMinutes(minutesThreshold).isAfter(priceUpdatedAt);
    }
    
    public BigDecimal getYearlyReturn() {
        if (previousClose == null || fiftyTwoWeekLow == null) {
            return BigDecimal.ZERO;
        }
        return previousClose.subtract(fiftyTwoWeekLow)
            .divide(fiftyTwoWeekLow, 4, java.math.RoundingMode.HALF_UP)
            .multiply(new BigDecimal("100"));
    }
}
