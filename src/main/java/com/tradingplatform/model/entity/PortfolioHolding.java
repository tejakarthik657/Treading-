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
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "portfolio_holdings", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "company_id"}),
       indexes = {@Index(name = "idx_portfolio_user", columnList = "user_id")})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioHolding {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer quantity = 0;
    
    @Column(name = "average_buy_price", precision = 10, scale = 2, nullable = false)
    private BigDecimal averageBuyPrice;
    
    @Column(name = "total_invested", precision = 15, scale = 2, nullable = false)
    private BigDecimal totalInvested;
    
    @Column(name = "current_value", precision = 15, scale = 2)
    private BigDecimal currentValue;
    
    @Column(name = "unrealized_pnl", precision = 15, scale = 2)
    private BigDecimal unrealizedPnl;
    
    @Column(name = "realized_pnl", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal realizedPnl = BigDecimal.ZERO;
    
    @Column(name = "first_bought_at")
    private LocalDateTime firstBoughtAt;
    
    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;
}
