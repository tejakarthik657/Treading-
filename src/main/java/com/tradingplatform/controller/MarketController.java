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

// =====================================================
// MarketController.java
// =====================================================
@RestController
@RequestMapping("/api/market")
@RequiredArgsConstructor
public class MarketController {
    
    private final CompanyRepository companyRepository;
    private final LiveQuoteRepository liveQuoteRepository;
    private final NewsRepository newsRepository;
    
    @GetMapping("/quotes")
    public ResponseEntity<?> getQuotes(@RequestParam List<String> symbols) {
        List<LiveQuote> quotes = new ArrayList<>();
        
        for (String symbol : symbols) {
            Company company = companyRepository.findBySymbol(symbol).orElse(null);
            if (company != null) {
                LiveQuote quote = liveQuoteRepository.findByCompany(company).orElse(null);
                if (quote != null) {
                    quotes.add(quote);
                }
            }
        }
        
        return ResponseEntity.ok(quotes);
    }
    
    @GetMapping("/movers")
    public ResponseEntity<?> getTopMovers() {
        List<LiveQuote> topGainers = liveQuoteRepository.findTop10ByOrderByChangePercentDesc();
        List<LiveQuote> topLosers = liveQuoteRepository.findTop10ByOrderByChangePercentAsc();
        List<LiveQuote> mostActive = liveQuoteRepository.findTop10ByOrderByVolumeDesc();
        
        return ResponseEntity.ok(Map.of(
                "topGainers", topGainers,
                "topLosers", topLosers,
                "mostActive", mostActive
        ));
    }
    
    @GetMapping("/news")
    public ResponseEntity<?> getMarketNews(
            @RequestParam(required = false) UUID companyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("publishedAt").descending());
        
        Page<News> news;
        if (companyId != null) {
            Company company = companyRepository.findById(companyId)
                    .orElseThrow(() -> new RuntimeException("Company not found"));
            news = newsRepository.findByCompany(company, pageRequest);
        } else {
            news = newsRepository.findAll(pageRequest);
        }
        
        return ResponseEntity.ok(Map.of(
                "news", news.getContent(),
                "currentPage", news.getNumber(),
                "totalPages", news.getTotalPages()
        ));
    }
    
    @GetMapping("/overview")
    public ResponseEntity<?> getMarketOverview() {
        long totalCompanies = companyRepository.countByStatus(CompanyStatus.ACTIVE);
        
        List<LiveQuote> allQuotes = liveQuoteRepository.findAll();
        long advancers = allQuotes.stream()
                .filter(q -> q.getChangePercent().compareTo(BigDecimal.ZERO) > 0)
                .count();
        long decliners = allQuotes.stream()
                .filter(q -> q.getChangePercent().compareTo(BigDecimal.ZERO) < 0)
                .count();
        
        return ResponseEntity.ok(Map.of(
                "totalCompanies", totalCompanies,
                "advancers", advancers,
                "decliners", decliners,
                "unchanged", totalCompanies - advancers - decliners,
                "marketSentiment", advancers > decliners ? "BULLISH" : "BEARISH"
        ));
    }
}
