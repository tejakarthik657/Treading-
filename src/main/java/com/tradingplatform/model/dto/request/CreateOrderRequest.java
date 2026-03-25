package com.tradingplatform.model.dto.request;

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


import com.tradingplatform.model.enums.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class CreateOrderRequest {
    @NotNull
    private UUID companyId;
    
    @NotNull
    private OrderType orderType;
    
    @NotNull
    private OrderSide side;
    
    @Min(1)
    @NotNull
    private Integer quantity;
    
    private BigDecimal price; // For limit orders
    private BigDecimal stopPrice; // For stop orders
}
