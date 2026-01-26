package com.tradingplatform.controller;

import com.tradingplatform.model.entity.Company;
import com.tradingplatform.model.enums.CompanySector;
import com.tradingplatform.model.dto.response.CompanyResponse;
import com.tradingplatform.model.dto.response.ApiResponse;
import com.tradingplatform.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {
    
    private final CompanyRepository companyRepository;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<CompanyResponse>>> getAllCompanies() {
        List<Company> companies = companyRepository.findAll();
        List<CompanyResponse> responses = companies.stream()
            .map(this::mapToResponse)
            .toList();
        return ResponseEntity.ok(ApiResponse.success(responses, "Companies retrieved"));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CompanyResponse>> getCompany(@PathVariable Long id) {
        return companyRepository.findById(id)
            .map(company -> ResponseEntity.ok(ApiResponse.success(mapToResponse(company), "Company retrieved")))
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
    
    @GetMapping("/symbol/{symbol}")
    public ResponseEntity<ApiResponse<CompanyResponse>> getBySymbol(@PathVariable String symbol) {
        return companyRepository.findBySymbol(symbol)
            .map(company -> ResponseEntity.ok(ApiResponse.success(mapToResponse(company), "Company retrieved")))
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
    
    @GetMapping("/sector/{sector}")
    public ResponseEntity<ApiResponse<List<CompanyResponse>>> getBySecr(@PathVariable CompanySector sector) {
        List<Company> companies = companyRepository.findBySector(sector);
        List<CompanyResponse> responses = companies.stream()
            .map(this::mapToResponse)
            .toList();
        return ResponseEntity.ok(ApiResponse.success(responses, "Companies retrieved"));
    }
    
    private CompanyResponse mapToResponse(Company company) {
        return CompanyResponse.builder()
            .id(company.getId())
            .symbol(company.getSymbol())
            .name(company.getName())
            .sector(company.getSector())
            .currentPrice(company.getCurrentPrice())
            .peRatio(company.getPeRatio())
            .dividendYield(company.getDividendYield())
            .marketCapBillion(company.getMarketCapBillion())
            .build();
    }
}
