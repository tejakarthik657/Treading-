package com.tradingplatform.controller;

import com.tradingplatform.model.entity.TradeInsight;
import com.tradingplatform.model.entity.Notification;
import com.tradingplatform.model.dto.response.ApiResponse;
import com.tradingplatform.repository.TradeInsightRepository;
import com.tradingplatform.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/insights")
@RequiredArgsConstructor
public class InsightController {
    
    private final TradeInsightRepository insightRepository;
    private final NotificationService notificationService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<TradeInsight>>> getAllInsights() {
        List<TradeInsight> insights = insightRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success(insights, "Insights retrieved"));
    }
    
    @GetMapping("/featured")
    public ResponseEntity<ApiResponse<List<TradeInsight>>> getFeaturedInsights() {
        List<TradeInsight> insights = insightRepository.findFeaturedInsights(5);
        return ResponseEntity.ok(ApiResponse.success(insights, "Featured insights retrieved"));
    }
    
    @GetMapping("/notifications/{userId}")
    public ResponseEntity<ApiResponse<List<Notification>>> getNotifications(@PathVariable Long userId) {
        List<Notification> notifications = notificationService.getUnreadNotifications(userId);
        return ResponseEntity.ok(ApiResponse.success(notifications, "Notifications retrieved"));
    }
    
    @PutMapping("/notifications/{notificationId}/read")
    public ResponseEntity<ApiResponse<Notification>> markAsRead(@PathVariable Long notificationId) {
        Notification notification = notificationService.markAsRead(notificationId);
        return ResponseEntity.ok(ApiResponse.success(notification, "Notification marked as read"));
    }
}
