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


import com.tradingplatform.model.entity.Notification;
import com.tradingplatform.model.entity.Order;
import com.tradingplatform.model.entity.User;
import com.tradingplatform.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;
    
    public void createTradeNotification(User user, Order order, BigDecimal executionPrice) {
        String message = String.format("%s order for %d shares of %s executed at $%.2f",
                order.getSide(), order.getQuantity(), order.getCompany().getSymbol(), executionPrice);
        
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", order.getId().toString());
        data.put("companySymbol", order.getCompany().getSymbol());
        data.put("price", executionPrice);
        data.put("quantity", order.getQuantity());
        data.put("side", order.getSide().toString());
        
        Notification notification = Notification.builder()
                .user(user)
                .type("trade_executed")
                .title("Trade Executed")
                .message(message)
                .data(data)
                .build();
        
        notificationRepository.save(notification);
        
        // Send via WebSocket
        messagingTemplate.convertAndSendToUser(
                user.getId().toString(),
                "/queue/notifications",
                notification
        );
    }
}
