package com.tradingplatform.controller;

import com.tradingplatform.model.dto.request.CreateOrderRequest;
import com.tradingplatform.model.dto.response.OrderResponse;
import com.tradingplatform.model.dto.response.ApiResponse;
import com.tradingplatform.service.TradingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/trading")
@RequiredArgsConstructor
public class TradingController {
    
    private final TradingService tradingService;
    
    @PostMapping("/orders")
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CreateOrderRequest request) {
        OrderResponse response = tradingService.createOrder(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(response, "Order created successfully"));
    }
    
    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getUserOrders(
            @RequestHeader("X-User-Id") Long userId) {
        List<OrderResponse> orders = tradingService.getUserOrders(userId);
        return ResponseEntity.ok(ApiResponse.success(orders, "Orders retrieved"));
    }
    
    @DeleteMapping("/orders/{orderId}")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(@PathVariable Long orderId) {
        OrderResponse response = tradingService.cancelOrder(orderId);
        return ResponseEntity.ok(ApiResponse.success(response, "Order cancelled"));
    }
    
    @GetMapping("/orders/{orderId}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrder(@PathVariable Long orderId) {
        // Get order by ID
        return ResponseEntity.ok(ApiResponse.success(null, "Order retrieved"));
    }
}
