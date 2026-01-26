package com.tradingplatform.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.tradingplatform.model.enums.CompanySector;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCompanyRequest {
    
    @NotBlank(message = "Symbol is required")
    private String symbol;
    
    @NotBlank(message = "Company name is required")
    private String name;
    
    @NotBlank(message = "Description is required")
    private String description;
    
    @NotNull(message = "Sector is required")
    private CompanySector sector;
    
    private BigDecimal marketCap;
    
    private Long employees;
    
    private Integer foundedYear;
    
    private String headquarters;
    
    private String websiteUrl;
    
    private String logoUrl;
    
    private String ceoName;
    
    @NotNull(message = "Initial price is required")
    @Positive(message = "Initial price must be positive")
    private BigDecimal currentPrice;
}
