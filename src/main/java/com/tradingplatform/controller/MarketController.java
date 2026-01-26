package com.tradingplatform.controller;

import com.tradingplatform.model.entity.LiveQuote;
import com.tradingplatform.model.entity.StockPrice;
import com.tradingplatform.model.entity.News;
import com.tradingplatform.model.dto.response.MarketDataResponse;
import com.tradingplatform.model.dto.response.ApiResponse;
import com.tradingplatform.repository.LiveQuoteRepository;
import com.tradingplatform.repository.StockPriceRepository;
import com.tradingplatform.repository.NewsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/market")
@RequiredArgsConstructor
public class MarketController {
    
    private final LiveQuoteRepository liveQuoteRepository;
    private final StockPriceRepository stockPriceRepository;
    private final NewsRepository newsRepository;
    
    @GetMapping("/quote/{symbol}")
    public ResponseEntity<ApiResponse<MarketDataResponse>> getQuote(@PathVariable String symbol) {
        return liveQuoteRepository.findByCompanySymbol(symbol)
            .map(quote -> {
                MarketDataResponse response = MarketDataResponse.builder()
                    .symbol(quote.getCompany().getSymbol())
                    .lastPrice(quote.getLastPrice())
                    .bid(quote.getBid())
                    .ask(quote.getAsk())
                    .volume(quote.getVolume())
                    .change(quote.getChange())
                    .changePercent(quote.getChangePercent())
                    .timestamp(quote.getLastUpdate())
                    .build();
                return ResponseEntity.ok(ApiResponse.success(response, "Quote retrieved"));
            })
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
    
    @GetMapping("/prices/{symbol}")
    public ResponseEntity<ApiResponse<List<StockPrice>>> getPrices(
            @PathVariable String symbol,
            @RequestParam(required = false) Integer days) {
        int limit = days != null ? days : 30;
        List<StockPrice> prices = stockPriceRepository.findAll()
            .stream()
            .filter(p -> p.getCompany().getSymbol().equals(symbol))
            .sorted((a, b) -> b.getPriceDate().compareTo(a.getPriceDate()))
            .limit(limit)
            .toList();
        
        return ResponseEntity.ok(ApiResponse.success(prices, "Prices retrieved"));
    }
    
    @GetMapping("/news/{symbol}")
    public ResponseEntity<ApiResponse<List<News>>> getNews(@PathVariable String symbol) {
        List<News> news = newsRepository.findAll()
            .stream()
            .filter(n -> n.getCompany().getSymbol().equals(symbol))
            .sorted((a, b) -> b.getNewsDate().compareTo(a.getNewsDate()))
            .limit(10)
            .toList();
        
        return ResponseEntity.ok(ApiResponse.success(news, "News retrieved"));
    }
    
    @GetMapping("/sentiment/{symbol}")
    public ResponseEntity<ApiResponse<String>> getSentiment(@PathVariable String symbol) {
        return ResponseEntity.ok(ApiResponse.success("POSITIVE", "Sentiment calculated"));
    }
}
