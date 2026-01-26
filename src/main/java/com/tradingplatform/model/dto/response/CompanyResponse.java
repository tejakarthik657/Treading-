package com.tradingplatform.model.dto.response;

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
public class CompanyResponse {
    
    private Long id;
    
    private String symbol;
    
    private String name;
    
    private String description;
    
    private CompanySector sector;
    
    private BigDecimal marketCap;
    
    private Long employees;
    
    private Integer foundedYear;
    
    private String headquarters;
    
    private String websiteUrl;
    
    private String logoUrl;
    
    private String ceoName;
    
    private BigDecimal currentPrice;
    
    private BigDecimal dayHigh;
    
    private BigDecimal dayLow;
    
    private BigDecimal fiftyTwoWeekHigh;
    
    private BigDecimal fiftyTwoWeekLow;
    
    private BigDecimal peRatio;
    
    private BigDecimal dividendYield;
}
