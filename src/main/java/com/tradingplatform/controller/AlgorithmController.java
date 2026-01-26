package com.tradingplatform.controller;

import com.tradingplatform.model.entity.TradingAlgorithm;
import com.tradingplatform.model.dto.response.ApiResponse;
import com.tradingplatform.repository.TradingAlgorithmRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/algorithms")
@RequiredArgsConstructor
public class AlgorithmController {
    
    private final TradingAlgorithmRepository algorithmRepository;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<TradingAlgorithm>>> getAllAlgorithms() {
        List<TradingAlgorithm> algorithms = algorithmRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success(algorithms, "Algorithms retrieved"));
    }
    
    @GetMapping("/public")
    public ResponseEntity<ApiResponse<List<TradingAlgorithm>>> getPublicAlgorithms() {
        List<TradingAlgorithm> algorithms = algorithmRepository.findAllPublicActive();
        return ResponseEntity.ok(ApiResponse.success(algorithms, "Public algorithms retrieved"));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TradingAlgorithm>> getAlgorithm(@PathVariable Long id) {
        return algorithmRepository.findById(id)
            .map(algo -> ResponseEntity.ok(ApiResponse.success(algo, "Algorithm retrieved")))
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
    
    @PostMapping("/{algorithmId}/subscribe")
    public ResponseEntity<ApiResponse<String>> subscribeToAlgorithm(
            @PathVariable Long algorithmId,
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(ApiResponse.success("Subscribed", "Subscription created"));
    }
}
