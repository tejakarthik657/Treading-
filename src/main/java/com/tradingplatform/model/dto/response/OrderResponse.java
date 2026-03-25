package com.tradingplatform.model.dto.response;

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


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private UUID id;
    private String companySymbol;
    private String companyName;
    private String orderType;
    private String side;
    private String status;
    private Integer quantity;
    private Integer filledQuantity;
    private BigDecimal price;
    private BigDecimal averageFillPrice;
    private BigDecimal totalCost;
    private BigDecimal commission;
    private LocalDateTime createdAt;
    private LocalDateTime filledAt;
}
