package com.tradingplatform.service;

import com.tradingplatform.model.entity.Company;
import com.tradingplatform.model.enums.CompanySector;
import com.tradingplatform.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * Generates sample companies and seed data for trading education.
 * Provides realistic company data across multiple sectors.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CompanyGeneratorService {
    
    private final CompanyRepository companyRepository;
    private final Random random = new Random();
    
    private static final Map<CompanySector, List<String>> COMPANIES_BY_SECTOR = Map.of(
        CompanySector.TECHNOLOGY, Arrays.asList("AAPL", "MSFT", "GOOG", "NVDA", "META", "TSLA", "CRM", "ADBE"),
        CompanySector.FINANCE, Arrays.asList("JPM", "BAC", "WFC", "GS", "MS", "BLK", "SCHW", "BX"),
        CompanySector.HEALTHCARE, Arrays.asList("JNJ", "UNH", "PFE", "ABBV", "MRK", "LLY", "AZN", "AMGN"),
        CompanySector.ENERGY, Arrays.asList("XOM", "CVX", "COP", "MPC", "PSX", "KMI", "NEE", "SO"),
        CompanySector.CONSUMER, Arrays.asList("WMT", "COST", "MCD", "SBUX", "NKE", "HD", "LOW", "AMZN"),
        CompanySector.INDUSTRIAL, Arrays.asList("BA", "CAT", "GE", "HON", "MMM", "ZBH", "EMR", "PH"),
        CompanySector.REAL_ESTATE, Arrays.asList("ARE", "PLD", "DLR", "CCI", "EQIX", "SPG", "EQR", "MAA"),
        CompanySector.TELECOM, Arrays.asList("T", "VZ", "TMUS", "CMCSA", "CHTR", "BEL"),
        CompanySector.MATERIALS, Arrays.asList("DD", "APD", "FCX", "NUE", "AA", "ALB"),
        CompanySector.UTILITIES, Arrays.asList("DUK", "UPS", "EXC", "AEP", "SRE", "AWK")
    );
    
    /**
     * Generate or update sample companies in database
     */
    public void generateSampleCompanies() {
        for (Map.Entry<CompanySector, List<String>> entry : COMPANIES_BY_SECTOR.entrySet()) {
            CompanySector sector = entry.getKey();
            for (String symbol : entry.getValue()) {
                if (!companyRepository.findBySymbol(symbol).isPresent()) {
                    generateCompany(symbol, sector);
                }
            }
        }
        log.info("Sample companies generation completed");
    }
    
    private void generateCompany(String symbol, CompanySector sector) {
        // Realistic price range based on stock type
        BigDecimal price = new BigDecimal(50 + random.nextDouble() * 450)
            .setScale(2, RoundingMode.HALF_UP);
        
        // Market cap: price * random shares (100M - 1B shares)
        long shares = 100_000_000 + (long) (random.nextDouble() * 900_000_000L);
        BigDecimal marketCap = price.multiply(new BigDecimal(shares))
            .divide(new BigDecimal("1_000_000_000"), 2, RoundingMode.HALF_UP);
        
        Company company = Company.builder()
            .symbol(symbol)
            .name(generateCompanyName(symbol, sector))
            .description(generateDescription(sector))
            .sector(sector)
            .marketCapBillion(marketCap)
            .employees((long) (1000 + random.nextInt(999_000)))
            .foundedYear(1980 + random.nextInt(44))
            .headquarters(generateCity())
            .websiteUrl("https://www." + symbol.toLowerCase() + ".com")
            .logoUrl("https://logo.clearbit.com/" + symbol.toLowerCase() + ".com")
            .ceoName(generateCeoName())
            .currentPrice(price)
            .peRatio(new BigDecimal(15 + random.nextDouble() * 20)
                .setScale(2, RoundingMode.HALF_UP))
            .dividendYield(new BigDecimal(random.nextDouble() * 5)
                .setScale(2, RoundingMode.HALF_UP))
            .weeklyHigh52(price.multiply(new BigDecimal(1.2))
                .setScale(2, RoundingMode.HALF_UP))
            .weeklyLow52(price.multiply(new BigDecimal(0.8))
                .setScale(2, RoundingMode.HALF_UP))
            .build();
        
        companyRepository.save(company);
        log.info("Created company: {} ({})", symbol, sector);
    }
    
    private String generateCompanyName(String symbol, CompanySector sector) {
        Map<String, String> names = Map.of(
            "AAPL", "Apple Inc",
            "MSFT", "Microsoft Corporation",
            "GOOG", "Alphabet Inc",
            "AMZN", "Amazon.com Inc",
            "TSLA", "Tesla Inc",
            "JPM", "JPMorgan Chase",
            "BA", "Boeing Company",
            "JNJ", "Johnson & Johnson"
        );
        return names.getOrDefault(symbol, symbol + " Corporation");
    }
    
    private String generateDescription(CompanySector sector) {
        String[] descriptions = {
            "Leading provider of innovative solutions in " + sector.toString().toLowerCase(),
            "Industry leader in " + sector.toString().toLowerCase() + " with strong fundamentals",
            "Global " + sector.toString().toLowerCase() + " company with diversified portfolio",
            "Well-established " + sector.toString().toLowerCase() + " firm with growth potential"
        };
        return descriptions[random.nextInt(descriptions.length)];
    }
    
    private String generateCity() {
        String[] cities = {"New York", "San Francisco", "Boston", "Chicago", "Seattle", "Austin", "Los Angeles"};
        return cities[random.nextInt(cities.length)];
    }
    
    private String generateCeoName() {
        String[] firstNames = {"John", "Jane", "Robert", "Maria", "Michael", "Sarah", "David", "Jennifer"};
        String[] lastNames = {"Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis"};
        return firstNames[random.nextInt(firstNames.length)] + " " + 
               lastNames[random.nextInt(lastNames.length)];
    }
}
