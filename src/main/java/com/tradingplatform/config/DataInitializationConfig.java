package com.tradingplatform.config;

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


import com.tradingplatform.model.entity.User;
import com.tradingplatform.model.enums.UserRole;
import com.tradingplatform.repository.CompanyRepository;
import com.tradingplatform.repository.UserRepository;
import com.tradingplatform.repository.TradingAlgorithmRepository;
import com.tradingplatform.service.CompanyGeneratorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;

/**
 * Automatic Data Initialization
 * 
 * This runs ONCE when the application starts for the FIRST TIME.
 * If data already exists, it skips initialization.
 * 
 * To enable: Set spring.profiles.active=dev,init in application.yml
 * To disable: Remove 'init' from active profiles
 */
@Configuration
@Slf4j
@RequiredArgsConstructor
@Profile("init") // ← Only runs when "init" profile is active
public class DataInitializationConfig {
    
    private final CompanyGeneratorService companyGenerator;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final TradingAlgorithmRepository algorithmRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Bean
    CommandLineRunner initializeData() {
        return args -> {
            log.info("🔍 Checking if database initialization is needed...");
            
            // Check if companies already exist
            long companyCount = companyRepository.count();
            long userCount = userRepository.count();
            long algorithmCount = algorithmRepository.count();
            
            if (companyCount > 0) {
                log.info("✅ Database already initialized ({} companies exist). Skipping.", companyCount);
                return;
            }
            
            log.info("🚀 First-time setup detected. Initializing database...");
            
            // Step 1: Create default admin user
            if (userCount == 0) {
                createDefaultAdmin();
            }
            
            // Step 2: Generate 150 companies
            log.info("📊 Generating 150 fake companies...");
            companyGenerator.generateAllCompanies();
            
            // Step 3: Seed trading algorithms
            if (algorithmCount == 0) {
                seedTradingAlgorithms();
            }
            
            log.info("✅ Database initialization completed successfully!");
            log.info("📈 System ready with {} companies", companyRepository.count());
        };
    }
    
    private void createDefaultAdmin() {
        log.info("👤 Creating default admin user...");
        
        User admin = User.builder()
                .email("admin@tradingplatform.com")
                .passwordHash(passwordEncoder.encode("admin123")) // ⚠️ Change in production!
                .fullName("System Administrator")
                .role(UserRole.ADMIN)
                .initialBalance(new BigDecimal("1000000.00"))
                .currentBalance(new BigDecimal("1000000.00"))
                .build();
        
        userRepository.save(admin);
        
        log.info("✅ Admin user created: admin@tradingplatform.com / admin123");
        log.warn("⚠️  IMPORTANT: Change admin password before production deployment!");
    }
    
    private void seedTradingAlgorithms() {
        log.info("🧠 Seeding trading algorithms...");
        
        // Create algorithm definitions for all 15 strategies
        createAlgorithm("SMA_CROSSOVER", "SMA Crossover", "TREND_MOMENTUM",
                "Golden cross (20-day SMA > 50-day SMA) signals uptrend. " +
                "Death cross signals downtrend.", 1);
        
        createAlgorithm("EMA_CROSSOVER", "EMA Crossover", "TREND_MOMENTUM",
                "Fast EMA (12) crossing slow EMA (26) indicates momentum change.", 1);
        
        createAlgorithm("RSI_STRATEGY", "RSI Strategy", "TREND_MOMENTUM",
                "RSI below 30 indicates oversold (buy), above 70 overbought (sell).", 1);
        
        createAlgorithm("MACD_SIGNAL", "MACD Signal", "TREND_MOMENTUM",
                "MACD line crossing signal line indicates momentum shifts.", 2);
        
        createAlgorithm("BOLLINGER_REVERSION", "Bollinger Bands Reversion", "MEAN_REVERSION",
                "Price touching bands indicates potential mean reversion.", 2);
        
        createAlgorithm("STOCHASTIC", "Stochastic Oscillator", "TREND_MOMENTUM",
                "Stochastic crossing 20 (oversold) or 80 (overbought) triggers signals.", 2);
        
        createAlgorithm("SUPERTREND", "SuperTrend", "TREND_MOMENTUM",
                "ATR-based trend following indicator with clear buy/sell signals.", 2);
        
        createAlgorithm("VWAP_REVERSION", "VWAP Reversion", "MEAN_REVERSION",
                "Price deviating >2% from VWAP suggests mean reversion trade.", 3);
        
        createAlgorithm("DONCHIAN_BREAKOUT", "Donchian Breakout", "TREND_MOMENTUM",
                "Breaking 20-day high/low channel indicates strong momentum.", 2);
        
        createAlgorithm("ADX_TREND", "ADX Trend Strength", "TREND_MOMENTUM",
                "ADX above 25 confirms strong trend worth trading.", 3);
        
        createAlgorithm("ZSCORE", "Z-Score Reversion", "MEAN_REVERSION",
                "Z-score beyond ±2 standard deviations signals reversion.", 3);
        
        createAlgorithm("PARABOLIC_SAR", "Parabolic SAR", "TREND_MOMENTUM",
                "SAR dots flipping position indicate trend reversal.", 2);
        
        createAlgorithm("SUPPORT_RESISTANCE", "Support/Resistance", "TREND_MOMENTUM",
                "Price bouncing off support/resistance levels creates opportunities.", 2);
        
        createAlgorithm("MA_RIBBON", "Moving Average Ribbon", "TREND_MOMENTUM",
                "Multiple MA alignment (10>20>50) confirms strong trend.", 3);
        
        createAlgorithm("VOLUME_WEIGHTED", "Volume Weighted", "TREND_MOMENTUM",
                "High volume confirming price moves validates trend strength.", 2);
        
        log.info("✅ Seeded {} trading algorithms", algorithmRepository.count());
    }
    
    private void createAlgorithm(String code, String name, String category, 
                                 String description, int complexity) {
        TradingAlgorithm algorithm = TradingAlgorithm.builder()
                .code(code)
                .name(name)
                .category(AlgorithmCategory.valueOf(category))
                .description(description)
                .complexityLevel(complexity)
                .isActive(true)
                .build();
        
        algorithmRepository.save(algorithm);
    }
}
