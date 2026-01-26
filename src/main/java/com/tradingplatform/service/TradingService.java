package com.tradingplatform.service;

import com.tradingplatform.model.dto.request.CreateOrderRequest;
import com.tradingplatform.model.dto.response.OrderResponse;
import com.tradingplatform.model.entity.*;
import com.tradingplatform.model.enums.OrderStatus;
import com.tradingplatform.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TradingService {
    
    private final OrderRepository orderRepository;
    private final TradeRepository tradeRepository;
    private final PortfolioRepository portfolioRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    
    public OrderResponse createOrder(Long userId, CreateOrderRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Company company = companyRepository.findById(request.getCompanyId())
            .orElseThrow(() -> new RuntimeException("Company not found"));
        
        Order order = Order.builder()
            .user(user)
            .company(company)
            .orderType(request.getOrderType())
            .side(request.getSide())
            .status(OrderStatus.PENDING)
            .quantity(request.getQuantity())
            .limitPrice(request.getLimitPrice())
            .stopPrice(request.getStopPrice())
            .filledQuantity(BigDecimal.ZERO)
            .commission(request.getQuantity().multiply(company.getCurrentPrice()).multiply(new BigDecimal("0.001")))
            .createdAt(LocalDateTime.now())
            .notes(request.getNotes())
            .build();
        
        order = orderRepository.save(order);
        return mapToOrderResponse(order);
    }
    
    public List<OrderResponse> getUserOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId)
            .stream()
            .map(this::mapToOrderResponse)
            .collect(Collectors.toList());
    }
    
    public OrderResponse cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found"));
        
        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.OPEN) {
            throw new RuntimeException("Cannot cancel " + order.getStatus() + " order");
        }
        
        order.setStatus(OrderStatus.CANCELLED);
        order = orderRepository.save(order);
        return mapToOrderResponse(order);
    }
    
    private OrderResponse mapToOrderResponse(Order order) {
        return OrderResponse.builder()
            .id(order.getId())
            .companyId(order.getCompany().getId())
            .symbol(order.getCompany().getSymbol())
            .orderType(order.getOrderType())
            .side(order.getSide())
            .status(order.getStatus())
            .quantity(order.getQuantity())
            .filledQuantity(order.getFilledQuantity())
            .limitPrice(order.getLimitPrice())
            .stopPrice(order.getStopPrice())
            .averageFillPrice(order.getAverageFillPrice())
            .commission(order.getCommission())
            .totalValue(order.getTotalValue())
            .createdAt(order.getCreatedAt())
            .executedAt(order.getExecutedAt())
            .build();
    }
}
