package com.tradingplatform.service;

import com.tradingplatform.model.entity.*;
import com.tradingplatform.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Generates market insights and analysis recommendations.
 * Creates educational content for the trading platform.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class InsightGenerationService {
    
    private final TradeInsightRepository insightRepository;
    private final CompanyRepository companyRepository;
    private final NewsRepository newsRepository;
    private final Random random = new Random();
    
    /**
     * Generate market insights
     */
    public void generateInsights() {
        List<Company> companies = companyRepository.findAll();
        
        for (Company company : companies) {
            try {
                generateInsightForCompany(company);
            } catch (Exception e) {
                log.error("Error generating insight for {}: {}", company.getSymbol(), e.getMessage());
            }
        }
    }
    
    private void generateInsightForCompany(Company company) {
        String[] insights = {
            "Technical analysis shows " + company.getSymbol() + " trading above 50-day MA",
            "Sector momentum positive for " + company.getSymbol() + " in " + company.getSector(),
            "Valuation metrics attractive with PE ratio at " + company.getPeRatio(),
            "Dividend yield of " + company.getDividendYield() + "% provides income opportunity",
            "Price near 52-week support level, potential reversal point",
            "Volume surge indicates institutional accumulation",
            "Technical breakout setup forming on weekly chart"
        };
        
        TradeInsight insight = TradeInsight.builder()
            .company(company)
            .insightType(random.nextBoolean() ? "TECHNICAL" : "FUNDAMENTAL")
            .content(insights[random.nextInt(insights.length)])
            .priority(random.nextInt(5) + 1) // 1-5
            .isPublished(true)
            .publishedAt(LocalDateTime.now())
            .metadata(new HashMap<>(Map.of(
                "confidence", String.valueOf(0.7 + random.nextDouble() * 0.3),
                "timeframe", "1D"
            )))
            .build();
        
        insightRepository.save(insight);
        log.debug("Generated insight for {}", company.getSymbol());
    }
    
    /**
     * Generate market news
     */
    public void generateNews(Company company) {
        String[] headlines = {
            company.getSymbol() + " posts strong quarterly earnings",
            "Analyst upgrades " + company.getSymbol() + " price target to $150",
            company.getSymbol() + " announces new product launch",
            "CEO of " + company.getSymbol() + " comments on market conditions",
            company.getSymbol() + " expands into new markets"
        };
        
        News news = News.builder()
            .company(company)
            .headline(headlines[random.nextInt(headlines.length)])
            .source("Financial News API")
            .sentiment(random.nextDouble() > 0.5 ? "POSITIVE" : "NEUTRAL")
            .impactScore(new BigDecimal(random.nextDouble() * 10)
                .setScale(1, java.math.RoundingMode.HALF_UP))
            .newsDate(LocalDateTime.now())
            .build();
        
        newsRepository.save(news);
    }
    
    /**
     * Get featured insights
     */
    public List<TradeInsight> getFeaturedInsights() {
        return insightRepository.findFeaturedInsights(5);
    }
}
