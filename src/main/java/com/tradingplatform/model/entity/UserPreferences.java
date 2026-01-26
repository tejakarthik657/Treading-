package com.tradingplatform.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_preferences")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPreferences {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
    
    @Column(name = "notify_on_signal", columnDefinition = "boolean default true")
    private Boolean notifyOnSignal;
    
    @Column(name = "notify_on_trade", columnDefinition = "boolean default true")
    private Boolean notifyOnTrade;
    
    @Column(name = "notify_on_portfolio_update", columnDefinition = "boolean default true")
    private Boolean notifyOnPortfolioUpdate;
    
    @Column(name = "dark_mode", columnDefinition = "boolean default false")
    private Boolean darkMode;
    
    @Column(name = "theme", length = 50)
    private String theme;
    
    @Column(name = "language", length = 10)
    private String language;
    
    @Column(name = "timezone", length = 50)
    private String timezone;
    
    @Column(name = "risk_level", length = 50)
    private String riskLevel;
    
    @Column(name = "preferred_chart_type", length = 50)
    private String preferredChartType;
    
    @Column(name = "two_factor_enabled", columnDefinition = "boolean default false")
    private Boolean twoFactorEnabled;
    
    @Column(name = "hide_portfolio", columnDefinition = "boolean default false")
    private Boolean hidePortfolio;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
