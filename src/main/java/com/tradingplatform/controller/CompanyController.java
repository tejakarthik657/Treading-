package com.tradingplatform.controller;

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


import com.tradingplatform.model.entity.Company;
import com.tradingplatform.model.entity.StockPrice;
import com.tradingplatform.model.enums.CompanyStatus;
import com.tradingplatform.repository.CompanyRepository;
import com.tradingplatform.repository.StockPriceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {
    
    private final CompanyRepository companyRepository;
    private final StockPriceRepository stockPriceRepository;
    
    @GetMapping
    public ResponseEntity<?> getAllCompanies(
            @RequestParam(required = false) String sector,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search
    ) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("marketCap").descending());
        
        Page<Company> companies;
        if (sector != null) {
            companies = companyRepository.findBySectorAndStatus(
                    CompanySector.valueOf(sector.toUpperCase()), 
                    CompanyStatus.ACTIVE, 
                    pageRequest
            );
        } else if (search != null) {
            companies = companyRepository.findByNameContainingIgnoreCaseOrSymbolContainingIgnoreCase(
                    search, search, pageRequest
            );
        } else {
            companies = companyRepository.findByStatus(CompanyStatus.ACTIVE, pageRequest);
        }
        
        return ResponseEntity.ok(Map.of(
                "companies", companies.getContent(),
                "currentPage", companies.getNumber(),
                "totalPages", companies.getTotalPages(),
                "totalItems", companies.getTotalElements()
        ));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getCompanyById(@PathVariable UUID id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found"));
        return ResponseEntity.ok(company);
    }
    
    @GetMapping("/{id}/history")
    public ResponseEntity<?> getStockHistory(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "1d") String timeframe,
            @RequestParam(defaultValue = "30") int limit
    ) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found"));
        
        List<StockPrice> history = stockPriceRepository.findByCompanyAndTimeframeOrderByTimestampDesc(
                company,
                Timeframe.valueOf(timeframe.toUpperCase().replace("M", "_MONTH")),
                PageRequest.of(0, limit)
        );
        
        java.util.Collections.reverse(history); // Chronological order
        
        return ResponseEntity.ok(Map.of(
                "symbol", company.getSymbol(),
                "timeframe", timeframe,
                "data", history
        ));
    }
    
    @GetMapping("/trending")
    public ResponseEntity<?> getTrendingCompanies() {
        List<Company> trending = companyRepository.findTop10ByStatusOrderByVolumeDesc(CompanyStatus.ACTIVE);
        return ResponseEntity.ok(trending);
    }
    
    @GetMapping("/sectors")
    public ResponseEntity<?> getSectorPerformance() {
        // Group companies by sector and calculate performance
        List<Object[]> sectorData = companyRepository.getSectorPerformance();
        return ResponseEntity.ok(sectorData);
    }
}
