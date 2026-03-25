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


import com.tradingplatform.model.enums.UserRole;
import com.tradingplatform.model.enums.AccountStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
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
    name = "users",
    indexes = {
        @Index(name = "idx_user_email", columnList = "email"),
        @Index(name = "idx_user_status", columnList = "status"),
        @Index(name = "idx_user_role", columnList = "role"),
        @Index(name = "idx_user_created_at", columnList = "created_at"),
        @Index(name = "idx_user_email_verified", columnList = "email_verified")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_email", columnNames = "email")
    }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Email
    @NotBlank
    @Column(unique = true, nullable = false, length = 255)
    private String email;
    
    @NotBlank
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;
    
    @NotBlank
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private UserRole role = UserRole.USER;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AccountStatus status = AccountStatus.PENDING;
    
    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;
    
    @Column(length = 20)
    private String phone;
    
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;
    
    @Column(length = 100)
    private String country;
    
    @Column(length = 100)
    private String city;
    
    // Portfolio & Balance Tracking
    @Column(name = "initial_balance", precision = 19, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal initialBalance = new BigDecimal("100000.00");
    
    @Column(name = "current_balance", precision = 19, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal currentBalance = new BigDecimal("100000.00");
    
    @Column(name = "total_profit_loss", precision = 19, scale = 2)
    @Builder.Default
    private BigDecimal totalProfitLoss = BigDecimal.ZERO;
    
    @Column(name = "win_rate", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal winRate = BigDecimal.ZERO;
    
    @Column(name = "total_trades")
    @Builder.Default
    private Integer totalTrades = 0;
    
    // Email & Verification
    @Column(name = "email_verified", nullable = false)
    @Builder.Default
    private Boolean emailVerified = false;
    
    @Column(name = "email_verified_at")
    private LocalDateTime emailVerifiedAt;
    
    @Column(name = "verification_token")
    private String verificationToken;
    
    @Column(name = "reset_token")
    private String resetToken;
    
    @Column(name = "reset_token_expiry")
    private LocalDateTime resetTokenExpiry;
    
    @Column(name = "two_factor_enabled")
    @Builder.Default
    private Boolean twoFactorEnabled = false;
    
    @Column(name = "two_factor_secret")
    private String twoFactorSecret;
    
    // Login & Activity Tracking
    @Column(name = "last_login")
    private LocalDateTime lastLogin;
    
    @Column(name = "last_login_ip")
    private String lastLoginIp;
    
    @Column(name = "login_count")
    @Builder.Default
    private Integer loginCount = 0;
    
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
        return status == AccountStatus.ACTIVE && deletedAt == null;
    }
    
    public boolean hasAvailableFunds(BigDecimal amount) {
        return currentBalance.compareTo(amount) >= 0;
    }
}
