package com.tradingplatform.service;

import com.tradingplatform.model.entity.*;
import com.tradingplatform.model.enums.SignalType;
import com.tradingplatform.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Manages user notifications for trading signals and market events.
 * Sends notifications for strong trading signals and price alerts.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final UserAlgorithmSubscriptionRepository subscriptionRepository;
    private final TradingSignalRepository signalRepository;
    private final UserPreferencesRepository preferencesRepository;
    
    /**
     * Notify users about strong trading signals
     */
    public void notifyAboutSignals() {
        List<TradingSignal> signals = signalRepository.findAll();
        
        for (TradingSignal signal : signals) {
            // Only notify for strong signals
            if (signal.getStrength().compareTo(new BigDecimal("2.0")) < 0) continue;
            
            // Find users subscribed to this algorithm
            List<UserAlgorithmSubscription> subscriptions = subscriptionRepository
                .findActiveSubscriptionsByAlgorithmId(signal.getAlgorithm().getId());
            
            for (UserAlgorithmSubscription subscription : subscriptions) {
                if (shouldNotifyUser(subscription.getUser(), signal)) {
                    createNotification(
                        subscription.getUser(),
                        "Signal Alert",
                        String.format("%s: %s signal for %s at $%.2f",
                            signal.getAlgorithm().getName(),
                            signal.getSignalType(),
                            signal.getCompany().getSymbol(),
                            signal.getPriceAtSignal()),
                        signal,
                        null
                    );
                    
                    if (subscription.isAutoTrade()) {
                        log.info("Auto-trade triggered for {} on {}", 
                            subscription.getUser().getUsername(), signal.getCompany().getSymbol());
                    }
                }
            }
        }
    }
    
    /**
     * Notify about price milestones
     */
    public void notifyAboutPriceMilestones(Company company, BigDecimal newPrice) {
        BigDecimal high52 = company.getWeeklyHigh52();
        BigDecimal low52 = company.getWeeklyLow52();
        
        List<User> users = userRepository.findAll();
        
        for (User user : users) {
            // Check for 52-week high
            if (newPrice.compareTo(high52) > 0) {
                createNotification(
                    user,
                    "Market Alert",
                    company.getSymbol() + " reached 52-week high: $" + newPrice,
                    null,
                    company
                );
            }
            // Check for 52-week low
            else if (newPrice.compareTo(low52) < 0) {
                createNotification(
                    user,
                    "Market Alert",
                    company.getSymbol() + " reached 52-week low: $" + newPrice,
                    null,
                    company
                );
            }
        }
    }
    
    /**
     * Create notification record
     */
    public Notification createNotification(User user, String title, String message, 
                                          TradingSignal signal, Company company) {
        Notification notification = Notification.builder()
            .user(user)
            .title(title)
            .message(message)
            .type("SIGNAL")
            .isRead(false)
            .tradingSignal(signal)
            .company(company)
            .createdAt(LocalDateTime.now())
            .build();
        
        return notificationRepository.save(notification);
    }
    
    /**
     * Mark notification as read
     */
    public Notification markAsRead(Long notificationId) {
        Optional<Notification> notification = notificationRepository.findById(notificationId);
        if (notification.isPresent()) {
            notification.get().setRead(true);
            return notificationRepository.save(notification.get());
        }
        return null;
    }
    
    /**
     * Get unread notifications for user
     */
    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository.findUnreadByUserId(userId);
    }
    
    /**
     * Get notification count for user
     */
    public long getUnreadCount(Long userId) {
        return notificationRepository.countUnreadByUserId(userId);
    }
    
    /**
     * Delete old notifications (older than 30 days)
     */
    public void cleanupOldNotifications() {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        List<Notification> oldNotifications = notificationRepository.findAll()
            .stream()
            .filter(n -> n.getCreatedAt().isBefore(thirtyDaysAgo))
            .toList();
        
        notificationRepository.deleteAll(oldNotifications);
        log.info("Cleaned up {} old notifications", oldNotifications.size());
    }
    
    private boolean shouldNotifyUser(User user, TradingSignal signal) {
        Optional<UserPreferences> prefs = preferencesRepository.findByUserId(user.getId());
        if (prefs.isEmpty()) return true;
        
        UserPreferences preferences = prefs.get();
        
        // Respect notification preferences
        if (!preferences.isNotificationsEnabled()) return false;
        
        // Only notify for STRONG signals or explicit user preference
        return signal.getSignalType() == SignalType.STRONG_BUY || 
               signal.getSignalType() == SignalType.STRONG_SELL;
    }
}
