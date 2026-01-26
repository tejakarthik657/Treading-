package com.tradingplatform.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BacktestRequest {
    
    @NotNull(message = "Algorithm ID is required")
    private Long algorithmId;
    
    @NotNull(message = "Company ID is required")
    private Long companyId;
    
    @NotNull(message = "Start date is required")
    private LocalDate startDate;
    
    @NotNull(message = "End date is required")
    private LocalDate endDate;
    
    private Double initialCapital;
    
    private List<String> parameters;
}
