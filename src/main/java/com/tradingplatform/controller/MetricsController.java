package com.tradingplatform.controller;

import com.tradingplatform.model.entity.UserMetrics;
import com.tradingplatform.model.dto.response.ApiResponse;
import com.tradingplatform.repository.UserMetricsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/metrics")
@RequiredArgsConstructor
public class MetricsController {
    
    private final UserMetricsRepository metricsRepository;
    
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<List<UserMetrics>>> getUserMetrics(@PathVariable Long userId) {
        List<UserMetrics> metrics = metricsRepository.findByUserIdOrderByDateDesc(userId);
        return ResponseEntity.ok(ApiResponse.success(metrics, "Metrics retrieved"));
    }
    
    @GetMapping("/{userId}/date/{date}")
    public ResponseEntity<ApiResponse<UserMetrics>> getMetricsForDate(
            @PathVariable Long userId,
            @PathVariable LocalDate date) {
        return metricsRepository.findByUserIdAndMetricDate(userId, date)
            .map(metrics -> ResponseEntity.ok(ApiResponse.success(metrics, "Metrics retrieved")))
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
    
    @GetMapping("/{userId}/summary")
    public ResponseEntity<ApiResponse<String>> getSummary(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success("Summary data", "Performance summary calculated"));
    }
}
