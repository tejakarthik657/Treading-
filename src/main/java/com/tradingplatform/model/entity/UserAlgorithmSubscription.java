package com.tradingplatform.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_algorithm_subscriptions", indexes = {
    @Index(name = "idx_user_algorithm", columnList = "user_id,algorithm_id", unique = true)
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAlgorithmSubscription {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "algorithm_id", nullable = false)
    private TradingAlgorithm algorithm;
    
    @Column(name = "is_active", columnDefinition = "boolean default true")
    private Boolean isActive;
    
    @Column(name = "follow_signals", columnDefinition = "boolean default true")
    private Boolean followSignals;
    
    @Column(name = "auto_trade", columnDefinition = "boolean default false")
    private Boolean autoTrade;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
