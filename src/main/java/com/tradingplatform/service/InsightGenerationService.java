package com.tradingplatform.service;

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


import com.tradingplatform.model.entity.*;
import com.tradingplatform.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class InsightGenerationService {
    
    private final TradeRepository tradeRepository;
    private final UserRepository userRepository;
    private final TradeInsightRepository insightRepository;
    private final UserMetricsRepository metricsRepository;
    private final OrderRepository orderRepository;
    private final PortfolioRepository portfolioRepository;
    
    // =====================================================
    // SCHEDULED JOB - Run every hour
    // =====================================================
    
    @Scheduled(cron = "0 0 * * * *") // Every hour
    @Transactional
    public void generateInsightsForAllUsers() {
        log.info("🧠 Generating trade insights for all users...");
        
        List<User> users = userRepository.findAll();
        for (User user : users) {
            try {
                generateInsightsForUser(user);
            } catch (Exception e) {
                log.error("Error generating insights for user {}: {}", 
                         user.getId(), e.getMessage());
            }
        }
    }
    
    // =====================================================
    // MAIN INSIGHT GENERATION
    // =====================================================
    
    @Transactional
    public void generateInsightsForUser(User user) {
        // Calculate today's metrics
        UserMetrics todayMetrics = calculateDailyMetrics(user, LocalDate.now());
        
        // Run all insight generators
        checkOvertrading(user, todayMetrics);
        checkRiskManagement(user, todayMetrics);
        checkLossStreak(user, todayMetrics);
        checkWinStreak(user, todayMetrics);
        checkTradingPatterns(user);
        checkPerformanceInsights(user, todayMetrics);
        checkBehavioralIssues(user, todayMetrics);
        checkEducationalNudges(user, todayMetrics);
        
        // Update trading score
        updateTradingScore(user, todayMetrics);
    }
    
    // =====================================================
    // 1. RISK RECOMMENDATIONS
    // =====================================================
    
    private void checkOvertrading(User user, UserMetrics metrics) {
        if (metrics.getTradesCount() > 20) {
            createInsight(user, 
                "RISK", 
                "WARNING",
                "⚠️ Overtrading Detected",
                String.format("You made %d trades today. Research shows overtrading " +
                    "reduces profitability by 40%%. Consider quality over quantity.",
                    metrics.getTradesCount()),
                "Limit yourself to 5-10 high-confidence trades per day. " +
                "Focus on better setups rather than more trades.",
                80
            );
        } else if (metrics.getTradesCount() > 15) {
            createInsight(user, 
                "RISK", 
                "INFO",
                "📊 High Trading Activity",
                String.format("You made %d trades today. This is above average.",
                    metrics.getTradesCount()),
                "Monitor your performance - ensure you're not forcing trades.",
                40
            );
        }
    }
    
    private void checkRiskManagement(User user, UserMetrics metrics) {
        BigDecimal userBalance = user.getCurrentBalance();
        BigDecimal maxPosition = metrics.getMaxPositionSize();
        
        if (maxPosition.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal riskPercent = maxPosition.divide(userBalance, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            
            if (riskPercent.compareTo(BigDecimal.valueOf(40)) > 0) {
                createInsight(user, 
                    "RISK", 
                    "CRITICAL",
                    "🚨 Dangerous Position Size",
                    String.format("You risked %.1f%% of your capital in a single trade! " +
                        "Professional traders never risk more than 2%% per trade.",
                        riskPercent),
                    "Use position sizing: Never risk more than 2% of capital on one trade. " +
                    "This protects you from catastrophic losses.",
                    100
                );
            } else if (riskPercent.compareTo(BigDecimal.valueOf(20)) > 0) {
                createInsight(user, 
                    "RISK", 
                    "WARNING",
                    "⚠️ High Risk Per Trade",
                    String.format("You're risking %.1f%% per trade. This is above recommended levels.",
                        riskPercent),
                    "Reduce position size to 2-5% of capital maximum.",
                    70
                );
            }
        }
    }
    
    // =====================================================
    // 2. BEHAVIORAL RECOMMENDATIONS
    // =====================================================
    
    private void checkLossStreak(User user, UserMetrics metrics) {
        if (metrics.getConsecutiveLosses() >= 5) {
            createInsight(user, 
                "BEHAVIOR", 
                "CRITICAL",
                "🛑 Loss Streak - Take a Break",
                String.format("You've lost %d trades in a row. Your emotional state " +
                    "is likely affecting decisions.",
                    metrics.getConsecutiveLosses()),
                "STOP TRADING NOW. Take a 24-hour break. Review your strategy. " +
                "Trading while emotional leads to revenge trading.",
                95
            );
        } else if (metrics.getConsecutiveLosses() >= 3) {
            createInsight(user, 
                "BEHAVIOR", 
                "WARNING",
                "⚠️ Losing Streak Detected",
                String.format("%d consecutive losses. This might indicate strategy issues.",
                    metrics.getConsecutiveLosses()),
                "Review your last few trades. Are you following your plan? " +
                "Consider reducing position size until you recover.",
                70
            );
        }
    }
    
    private void checkWinStreak(User user, UserMetrics metrics) {
        if (metrics.getConsecutiveWins() >= 7) {
            createInsight(user, 
                "BEHAVIOR", 
                "WARNING",
                "🎯 Exceptional Win Streak",
                String.format("%d wins in a row! Great job, but stay cautious.",
                    metrics.getConsecutiveWins()),
                "Winning streaks can lead to overconfidence. Stick to your risk rules. " +
                "Don't increase position sizes just because you're winning.",
                60
            );
        }
    }
    
    private void checkBehavioralIssues(User user, UserMetrics metrics) {
        // Revenge trading detection
        List<Trade> recentTrades = tradeRepository
                .findTop10ByUserOrderByExecutedAtDesc(user);
        
        if (recentTrades.size() >= 5) {
            // Check if trades are happening too quickly after losses
            for (int i = 0; i < recentTrades.size() - 1; i++) {
                Trade trade1 = recentTrades.get(i);
                Trade trade2 = recentTrades.get(i + 1);
                
                // Calculate P&L for trade2
                BigDecimal pnl = calculateTradePnL(trade2);
                
                if (pnl.compareTo(BigDecimal.ZERO) < 0) {
                    Duration timeBetween = Duration.between(
                        trade2.getExecutedAt(), 
                        trade1.getExecutedAt()
                    );
                    
                    // If next trade within 5 minutes after a loss
                    if (timeBetween.toMinutes() < 5) {
                        createInsight(user, 
                            "BEHAVIOR", 
                            "WARNING",
                            "⚡ Revenge Trading Detected",
                            "You're placing trades immediately after losses. " +
                            "This is revenge trading - a major cause of account blowups.",
                            "Wait at least 30 minutes after a loss before next trade. " +
                            "Emotional trading destroys accounts.",
                            85
                        );
                        break;
                    }
                }
            }
        }
        
        // Early exit pattern
        if (metrics.getAvgHoldingTimeMinutes() < 5 && metrics.getTradesCount() > 10) {
            createInsight(user, 
                "BEHAVIOR", 
                "INFO",
                "⏱️ Very Short Holding Times",
                String.format("Your average hold time is %d minutes. " +
                    "You might be exiting trades too early.",
                    metrics.getAvgHoldingTimeMinutes()),
                "Give your trades room to breathe. Set profit targets and stick to them. " +
                "Constant monitoring leads to premature exits.",
                50
            );
        }
    }
    
    // =====================================================
    // 3. PERFORMANCE INSIGHTS
    // =====================================================
    
    private void checkPerformanceInsights(User user, UserMetrics metrics) {
        if (metrics.getWinRate().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal winRate = metrics.getWinRate();
            
            if (winRate.compareTo(BigDecimal.valueOf(70)) > 0) {
                createInsight(user, 
                    "PERFORMANCE", 
                    "INFO",
                    "🎉 Excellent Win Rate!",
                    String.format("%.1f%% win rate today! You're in the top 10%% of traders.",
                        winRate),
                    "Great job! Remember to maintain your discipline even during winning streaks.",
                    30
                );
            } else if (winRate.compareTo(BigDecimal.valueOf(30)) < 0) {
                createInsight(user, 
                    "PERFORMANCE", 
                    "WARNING",
                    "📉 Low Win Rate",
                    String.format("%.1f%% win rate today. Your strategy might need adjustment.",
                        winRate),
                    "Review your entry criteria. Are you entering too early? " +
                    "Consider paper trading your strategy for a week.",
                    75
                );
            }
        }
        
        // Check if losing trades are bigger than winning trades
        if (metrics.getAvgLoss().abs().compareTo(metrics.getAvgProfit()) > 0) {
            BigDecimal ratio = metrics.getAvgLoss().abs()
                    .divide(metrics.getAvgProfit(), 2, RoundingMode.HALF_UP);
            
            createInsight(user, 
                "PERFORMANCE", 
                "WARNING",
                "💸 Losses Bigger Than Wins",
                String.format("Your average loss ($%.2f) is %.1fx larger than average win ($%.2f).",
                    metrics.getAvgLoss(), ratio, metrics.getAvgProfit()),
                "This is a red flag. Use stop losses to limit downside. " +
                "Let winners run, cut losers early.",
                80
            );
        }
    }
    
    private void checkTradingPatterns(User user) {
        // Analyze time-based patterns
        List<Trade> last30DaysTrades = tradeRepository
                .findByUserAndExecutedAtAfter(
                    user, 
                    LocalDateTime.now().minusDays(30)
                );
        
        if (last30DaysTrades.size() >= 20) {
            Map<Integer, BigDecimal> hourlyPnL = new HashMap<>();
            
            for (Trade trade : last30DaysTrades) {
                int hour = trade.getExecutedAt().getHour();
                BigDecimal pnl = calculateTradePnL(trade);
                
                hourlyPnL.merge(hour, pnl, BigDecimal::add);
            }
            
            // Find best and worst hours
            int bestHour = -1;
            int worstHour = -1;
            BigDecimal bestPnL = BigDecimal.valueOf(Double.NEGATIVE_INFINITY);
            BigDecimal worstPnL = BigDecimal.valueOf(Double.POSITIVE_INFINITY);
            
            for (Map.Entry<Integer, BigDecimal> entry : hourlyPnL.entrySet()) {
                if (entry.getValue().compareTo(bestPnL) > 0) {
                    bestPnL = entry.getValue();
                    bestHour = entry.getKey();
                }
                if (entry.getValue().compareTo(worstPnL) < 0) {
                    worstPnL = entry.getValue();
                    worstHour = entry.getKey();
                }
            }
            
            if (bestHour != -1 && worstHour != -1 && 
                worstPnL.compareTo(BigDecimal.ZERO) < 0) {
                createInsight(user, 
                    "PERFORMANCE", 
                    "INFO",
                    "⏰ Time-Based Pattern Detected",
                    String.format("Your best trading hour is %d:00 (profitable). " +
                        "Your worst is %d:00 (losing).",
                        bestHour, worstHour),
                    String.format("Consider avoiding trading during %d:00-%d:00. " +
                        "Focus on your high-performance hours.",
                        worstHour, worstHour + 1),
                    60
                );
            }
        }
    }
    
    // =====================================================
    // 4. EDUCATIONAL NUDGES
    // =====================================================
    
    private void checkEducationalNudges(User user, UserMetrics metrics) {
        // First-time high loss
        if (metrics.getMaxLoss().abs().compareTo(BigDecimal.valueOf(1000)) > 0) {
            List<TradeInsight> existingInsights = insightRepository
                    .findByUserAndType(user, "EDUCATION");
            
            boolean hasLossEducation = existingInsights.stream()
                    .anyMatch(i -> i.getTitle().contains("Managing Losses"));
            
            if (!hasLossEducation) {
                createInsight(user, 
                    "EDUCATION", 
                    "INFO",
                    "📚 Learn: Managing Losses",
                    String.format("You experienced a $%.2f loss today. This is a learning opportunity.",
                        metrics.getMaxLoss().abs()),
                    "Read our guide: 'How Professional Traders Handle Losses'. " +
                    "Learn about stop losses, position sizing, and emotional control.",
                    65
                );
            }
        }
        
        // Low win rate education
        if (metrics.getWinRate().compareTo(BigDecimal.valueOf(40)) < 0 && 
            metrics.getTradesCount() > 10) {
            createInsight(user, 
                "EDUCATION", 
                "INFO",
                "📖 Recommended: Strategy Development",
                "Your win rate suggests you might benefit from strategy refinement.",
                "Complete our course: 'Building a Profitable Trading Strategy'. " +
                "Learn technical analysis, entry criteria, and backtesting.",
                70
            );
        }
    }
    
    // =====================================================
    // TRADING SCORE CALCULATION
    // =====================================================
    
    private void updateTradingScore(User user, UserMetrics metrics) {
        int score = 100;
        
        // Penalize overtrading
        if (metrics.getTradesCount() > 20) {
            score -= (metrics.getTradesCount() - 20) * 2;
        }
        
        // Penalize loss streaks
        if (metrics.getConsecutiveLosses() >= 3) {
            score -= metrics.getConsecutiveLosses() * 10;
        }
        
        // Penalize high risk
        if (metrics.getMaxPositionSize().compareTo(user.getCurrentBalance().multiply(BigDecimal.valueOf(0.2))) > 0) {
            score -= 20;
        }
        
        // Reward good win rate
        if (metrics.getWinRate().compareTo(BigDecimal.valueOf(60)) > 0) {
            score += 10;
        }
        
        // Reward profit/loss ratio
        if (metrics.getAvgProfit().compareTo(BigDecimal.ZERO) > 0 && 
            metrics.getAvgLoss().compareTo(BigDecimal.ZERO) < 0) {
            BigDecimal ratio = metrics.getAvgProfit().divide(
                metrics.getAvgLoss().abs(), 2, RoundingMode.HALF_UP
            );
            if (ratio.compareTo(BigDecimal.valueOf(1.5)) > 0) {
                score += 15;
            }
        }
        
        score = Math.max(0, Math.min(100, score));
        metrics.setTradingScore(score);
        metricsRepository.save(metrics);
    }
    
    // =====================================================
    // HELPER METHODS
    // =====================================================
    
    private UserMetrics calculateDailyMetrics(User user, LocalDate date) {
        UserMetrics metrics = metricsRepository.findByUserAndDate(user, date)
                .orElse(UserMetrics.builder()
                        .user(user)
                        .date(date)
                        .build());
        
        List<Trade> todayTrades = tradeRepository.findByUserAndExecutedAtBetween(
                user,
                date.atStartOfDay(),
                date.atTime(23, 59, 59)
        );
        
        if (todayTrades.isEmpty()) {
            return metrics;
        }
        
        int profitable = 0;
        int losing = 0;
        BigDecimal totalPnL = BigDecimal.ZERO;
        BigDecimal totalProfit = BigDecimal.ZERO;
        BigDecimal totalLoss = BigDecimal.ZERO;
        BigDecimal maxProfit = BigDecimal.ZERO;
        BigDecimal maxLoss = BigDecimal.ZERO;
        BigDecimal maxPositionSize = BigDecimal.ZERO;
        long totalHoldingMinutes = 0;
        
        int consecutiveWins = 0;
        int consecutiveLosses = 0;
        int currentStreak = 0;
        boolean isWinStreak = false;
        
        for (Trade trade : todayTrades) {
            BigDecimal pnl = calculateTradePnL(trade);
            totalPnL = totalPnL.add(pnl);
            
            if (pnl.compareTo(BigDecimal.ZERO) > 0) {
                profitable++;
                totalProfit = totalProfit.add(pnl);
                maxProfit = maxProfit.max(pnl);
                
                if (isWinStreak) {
                    currentStreak++;
                } else {
                    isWinStreak = true;
                    currentStreak = 1;
                }
            } else {
                losing++;
                totalLoss = totalLoss.add(pnl);
                maxLoss = maxLoss.min(pnl);
                
                if (!isWinStreak) {
                    currentStreak++;
                } else {
                    isWinStreak = false;
                    currentStreak = 1;
                }
            }
            
            consecutiveWins = isWinStreak ? currentStreak : 0;
            consecutiveLosses = !isWinStreak ? currentStreak : 0;
            
            maxPositionSize = maxPositionSize.max(trade.getTotalAmount());
        }
        
        BigDecimal winRate = BigDecimal.ZERO;
        if (todayTrades.size() > 0) {
            winRate = BigDecimal.valueOf(profitable)
                    .divide(BigDecimal.valueOf(todayTrades.size()), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }
        
        BigDecimal avgProfit = profitable > 0 
                ? totalProfit.divide(BigDecimal.valueOf(profitable), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        
        BigDecimal avgLoss = losing > 0
                ? totalLoss.divide(BigDecimal.valueOf(losing), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        
        metrics.setTradesCount(todayTrades.size());
        metrics.setProfitableTrades(profitable);
        metrics.setLosingTrades(losing);
        metrics.setTotalPnl(totalPnL);
        metrics.setWinRate(winRate);
        metrics.setAvgProfit(avgProfit);
        metrics.setAvgLoss(avgLoss);
        metrics.setMaxProfit(maxProfit);
        metrics.setMaxLoss(maxLoss);
        metrics.setMaxPositionSize(maxPositionSize);
        metrics.setConsecutiveWins(consecutiveWins);
        metrics.setConsecutiveLosses(consecutiveLosses);
        
        return metricsRepository.save(metrics);
    }
    
    private BigDecimal calculateTradePnL(Trade trade) {
        // Simple P&L calculation
        // For BUY: current_price - buy_price
        // For SELL: sell_price - avg_buy_price
        // This is simplified - you'll enhance based on your portfolio logic
        return BigDecimal.ZERO; // Implement based on your trade model
    }
    
    private void createInsight(User user, String type, String severity, 
                              String title, String message, String recommendation, 
                              int impactScore) {
        // Check if similar insight already exists today
        List<TradeInsight> existingToday = insightRepository
                .findByUserAndCreatedAtAfter(user, LocalDateTime.now().minusHours(24));
        
        boolean exists = existingToday.stream()
                .anyMatch(i -> i.getTitle().equals(title));
        
        if (!exists) {
            TradeInsight insight = TradeInsight.builder()
                    .user(user)
                    .type(type)
                    .severity(severity)
                    .title(title)
                    .message(message)
                    .recommendation(recommendation)
                    .impactScore(impactScore)
                    .build();
            
            insightRepository.save(insight);
            log.info("Created insight for user {}: {}", user.getId(), title);
        }
    }
}
