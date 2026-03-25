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
public class CreateCompanyRequest {
    @NotBlank
    @Size(min = 1, max = 10)
    private String symbol;
    
    @NotBlank
    private String name;
    
    @NotNull
    private CompanySector sector;
    
    private String description;
    private String industry;
    
    @NotNull
    @DecimalMin("0.01")
    private BigDecimal ipoPrice;
    
    @DecimalMin("0.001")
    @DecimalMax("0.3")
    private BigDecimal volatility;
    
    @DecimalMin("-0.01")
    @DecimalMax("0.01")
    private BigDecimal drift;
    
    private String logoUrl;
    private String website;
    private Integer foundedYear;
    private String headquarters;
    private String ceo;
    private Integer employees;
}
