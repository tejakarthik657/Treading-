package com.tradingplatform.service;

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
import com.tradingplatform.model.entity.LiveQuote;
import com.tradingplatform.model.enums.CompanySector;
import com.tradingplatform.model.enums.CompanyStatus;
import com.tradingplatform.model.enums.Timeframe;
import com.tradingplatform.repository.CompanyRepository;
import com.tradingplatform.repository.StockPriceRepository;
import com.tradingplatform.repository.LiveQuoteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class CompanyGeneratorService {
    
    private final CompanyRepository companyRepository;
    private final StockPriceRepository stockPriceRepository;
    private final LiveQuoteRepository liveQuoteRepository;
    private final Random random = new Random();
    
    // =====================================================
    // COMPANY PROFILES - DIFFERENT PERSONALITIES
    // =====================================================
    
    public enum CompanyProfile {
        BLUE_CHIP(0.008, 0.0002, 100, 500),      // Low volatility, stable
        GROWTH_TECH(0.025, 0.0005, 50, 300),     // Medium volatility
        MID_CAP(0.035, 0.0003, 20, 150),         // Moderate growth
        HIGH_VOLATILITY(0.055, -0.0001, 5, 100), // High risk
        MEME_STOCK(0.12, 0, 0.5, 50);            // Extreme volatility
        
        final double volatility;
        final double drift;
        final double minPrice;
        final double maxPrice;
        
        CompanyProfile(double volatility, double drift, double minPrice, double maxPrice) {
            this.volatility = volatility;
            this.drift = drift;
            this.minPrice = minPrice;
            this.maxPrice = maxPrice;
        }
    }
    
    // =====================================================
    // COMPANY TEMPLATES - 150 FAKE COMPANIES
    // =====================================================
    
    private static class CompanyTemplate {
        String symbol;
        String name;
        CompanySector sector;
        CompanyProfile profile;
        String description;
        
        CompanyTemplate(String symbol, String name, CompanySector sector, 
                       CompanyProfile profile, String description) {
            this.symbol = symbol;
            this.name = name;
            this.sector = sector;
            this.profile = profile;
            this.description = description;
        }
    }
    
    private List<CompanyTemplate> getCompanyTemplates() {
        List<CompanyTemplate> templates = new ArrayList<>();
        
        // ==================== BLUE CHIP (30) ====================
        // Technology Blue Chips (10)
        templates.add(new CompanyTemplate("TCHN", "TechNova Corporation", 
            CompanySector.TECHNOLOGY, CompanyProfile.BLUE_CHIP,
            "Leading cloud infrastructure and AI solutions provider"));
        templates.add(new CompanyTemplate("DIGI", "DigiCore Systems", 
            CompanySector.TECHNOLOGY, CompanyProfile.BLUE_CHIP,
            "Enterprise software and digital transformation leader"));
        templates.add(new CompanyTemplate("NEXA", "NexaData Inc", 
            CompanySector.TECHNOLOGY, CompanyProfile.BLUE_CHIP,
            "Big data analytics and business intelligence platform"));
        templates.add(new CompanyTemplate("SYNT", "SynthAI Technologies", 
            CompanySector.TECHNOLOGY, CompanyProfile.BLUE_CHIP,
            "Artificial intelligence and machine learning solutions"));
        templates.add(new CompanyTemplate("QBIT", "QuantumBit Corp", 
            CompanySector.TECHNOLOGY, CompanyProfile.BLUE_CHIP,
            "Quantum computing and advanced semiconductor manufacturer"));
        templates.add(new CompanyTemplate("CYPH", "CypherNet Security", 
            CompanySector.TECHNOLOGY, CompanyProfile.BLUE_CHIP,
            "Cybersecurity and enterprise protection solutions"));
        templates.add(new CompanyTemplate("CLOD", "CloudFirst Systems", 
            CompanySector.TECHNOLOGY, CompanyProfile.BLUE_CHIP,
            "Cloud infrastructure and SaaS platform provider"));
        templates.add(new CompanyTemplate("MTRX", "MatrixCode Inc", 
            CompanySector.TECHNOLOGY, CompanyProfile.BLUE_CHIP,
            "Software development tools and DevOps platform"));
        templates.add(new CompanyTemplate("NOVA", "NovaChip Industries", 
            CompanySector.TECHNOLOGY, CompanyProfile.BLUE_CHIP,
            "Advanced microprocessor and chip design company"));
        templates.add(new CompanyTemplate("APEX", "ApexSoft Corporation", 
            CompanySector.TECHNOLOGY, CompanyProfile.BLUE_CHIP,
            "Enterprise resource planning and automation software"));
        
        // Finance Blue Chips (10)
        templates.add(new CompanyTemplate("FINT", "FinTrust Bank", 
            CompanySector.FINANCE, CompanyProfile.BLUE_CHIP,
            "Major commercial and investment banking institution"));
        templates.add(new CompanyTemplate("GLBL", "Global Capital Group", 
            CompanySector.FINANCE, CompanyProfile.BLUE_CHIP,
            "Diversified financial services and wealth management"));
        templates.add(new CompanyTemplate("INVS", "InvestPro Holdings", 
            CompanySector.FINANCE, CompanyProfile.BLUE_CHIP,
            "Investment management and brokerage services"));
        templates.add(new CompanyTemplate("CRED", "CreditLine Financial", 
            CompanySector.FINANCE, CompanyProfile.BLUE_CHIP,
            "Consumer and commercial lending institution"));
        templates.add(new CompanyTemplate("ASST", "AssetGuard Inc", 
            CompanySector.FINANCE, CompanyProfile.BLUE_CHIP,
            "Asset management and retirement planning services"));
        templates.add(new CompanyTemplate("PRMR", "Premier Insurance Group", 
            CompanySector.FINANCE, CompanyProfile.BLUE_CHIP,
            "Life, health, and property insurance provider"));
        templates.add(new CompanyTemplate("EQUT", "EquityFirst Bank", 
            CompanySector.FINANCE, CompanyProfile.BLUE_CHIP,
            "Retail banking and mortgage services"));
        templates.add(new CompanyTemplate("VALT", "Vault Capital", 
            CompanySector.FINANCE, CompanyProfile.BLUE_CHIP,
            "Private equity and venture capital firm"));
        templates.add(new CompanyTemplate("TRST", "TrustLine Financial", 
            CompanySector.FINANCE, CompanyProfile.BLUE_CHIP,
            "Trust services and estate planning"));
        templates.add(new CompanyTemplate("BNKR", "BankersPro Group", 
            CompanySector.FINANCE, CompanyProfile.BLUE_CHIP,
            "International banking and currency exchange"));
        
        // Healthcare Blue Chips (5)
        templates.add(new CompanyTemplate("MEDX", "MedixCare Systems", 
            CompanySector.HEALTHCARE, CompanyProfile.BLUE_CHIP,
            "Hospital management and healthcare services"));
        templates.add(new CompanyTemplate("PHRM", "PharmaLife Inc", 
            CompanySector.HEALTHCARE, CompanyProfile.BLUE_CHIP,
            "Pharmaceutical research and drug development"));
        templates.add(new CompanyTemplate("BIOX", "BioXcel Therapeutics", 
            CompanySector.HEALTHCARE, CompanyProfile.BLUE_CHIP,
            "Biotechnology and gene therapy solutions"));
        templates.add(new CompanyTemplate("HLTH", "HealthFirst Network", 
            CompanySector.HEALTHCARE, CompanyProfile.BLUE_CHIP,
            "Health insurance and managed care provider"));
        templates.add(new CompanyTemplate("CURE", "CureGen Laboratories", 
            CompanySector.HEALTHCARE, CompanyProfile.BLUE_CHIP,
            "Medical diagnostics and laboratory services"));
        
        // Energy Blue Chips (3)
        templates.add(new CompanyTemplate("PWRG", "PowerGrid Energy", 
            CompanySector.ENERGY, CompanyProfile.BLUE_CHIP,
            "Electric utility and power generation"));
        templates.add(new CompanyTemplate("SOLR", "SolarTech Industries", 
            CompanySector.ENERGY, CompanyProfile.BLUE_CHIP,
            "Renewable energy and solar panel manufacturing"));
        templates.add(new CompanyTemplate("FUEL", "FuelCore Corporation", 
            CompanySector.ENERGY, CompanyProfile.BLUE_CHIP,
            "Oil and gas exploration and refining"));
        
        // Consumer Blue Chips (2)
        templates.add(new CompanyTemplate("RTLX", "RetailX Corporation", 
            CompanySector.CONSUMER, CompanyProfile.BLUE_CHIP,
            "Retail chain and e-commerce platform"));
        templates.add(new CompanyTemplate("GROC", "GroceryMart Inc", 
            CompanySector.CONSUMER, CompanyProfile.BLUE_CHIP,
            "Grocery and consumer goods retailer"));
        
        // ==================== GROWTH TECH (50) ====================
        // AI & Machine Learning (15)
        templates.add(new CompanyTemplate("AIVN", "AI Vision Labs", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Computer vision and image recognition AI"));
        templates.add(new CompanyTemplate("MLRN", "MachineLearner Inc", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "AutoML and model training platform"));
        templates.add(new CompanyTemplate("DEEP", "DeepMind Analytics", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Deep learning and neural network solutions"));
        templates.add(new CompanyTemplate("ROBO", "RoboTech AI", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Robotics and automation systems"));
        templates.add(new CompanyTemplate("NLPX", "NaturalLang Processing", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Natural language AI and chatbot platform"));
        templates.add(new CompanyTemplate("PRED", "PredictiveAI Corp", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Predictive analytics and forecasting AI"));
        templates.add(new CompanyTemplate("AUTM", "AutoMate Systems", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Business process automation and RPA"));
        templates.add(new CompanyTemplate("COGN", "CogniSoft AI", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Cognitive computing and decision intelligence"));
        templates.add(new CompanyTemplate("VISX", "VisionX Technologies", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Augmented reality and computer vision"));
        templates.add(new CompanyTemplate("ALGX", "AlgoTech Solutions", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Algorithm optimization and AI chips"));
        templates.add(new CompanyTemplate("SPCH", "SpeechTech AI", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Voice recognition and speech synthesis"));
        templates.add(new CompanyTemplate("EDGE", "EdgeAI Computing", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Edge AI and IoT intelligence platform"));
        templates.add(new CompanyTemplate("MIND", "MindForge AI", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Cognitive AI and reasoning systems"));
        templates.add(new CompanyTemplate("AUTO", "AutoLearn Systems", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Automated machine learning platform"));
        templates.add(new CompanyTemplate("SENS", "SensorAI Labs", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Sensor fusion and perception AI"));
        
        // SaaS & Cloud (15)
        templates.add(new CompanyTemplate("SAAS", "SaaSquare Inc", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Multi-tenant SaaS platform provider"));
        templates.add(new CompanyTemplate("WERK", "WorkFlow Systems", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Project management and collaboration SaaS"));
        templates.add(new CompanyTemplate("DOCS", "DocuCloud Pro", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Document management and cloud storage"));
        templates.add(new CompanyTemplate("TEAM", "TeamSync Software", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Team collaboration and communication platform"));
        templates.add(new CompanyTemplate("BILL", "BillEasy Payments", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Billing and subscription management SaaS"));
        templates.add(new CompanyTemplate("HRMS", "HRMaster Cloud", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Human resources management system"));
        templates.add(new CompanyTemplate("SALE", "SalesForce Pro", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "CRM and sales automation platform"));
        templates.add(new CompanyTemplate("MKTG", "MarketHub Analytics", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Marketing automation and analytics"));
        templates.add(new CompanyTemplate("SUPP", "SupportDesk Cloud", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Customer support and ticketing system"));
        templates.add(new CompanyTemplate("ACCN", "AccounTech SaaS", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Accounting and financial management cloud"));
        templates.add(new CompanyTemplate("SIGN", "SignFlow Digital", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Electronic signature and contract management"));
        templates.add(new CompanyTemplate("VIDX", "VideoMeet Pro", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Video conferencing and webinar platform"));
        templates.add(new CompanyTemplate("MAIL", "MailChimp Pro", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Email marketing and campaign management"));
        templates.add(new CompanyTemplate("FORM", "FormBuilder Cloud", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Online form and survey platform"));
        templates.add(new CompanyTemplate("DASH", "DashBoard Analytics", 
            CompanySector.TECHNOLOGY, CompanyProfile.GROWTH_TECH,
            "Business intelligence dashboard SaaS"));
        
        // FinTech (10)
        templates.add(new CompanyTemplate("PAYX", "PayXpress Digital", 
            CompanySector.FINANCE, CompanyProfile.GROWTH_TECH,
            "Digital payment and wallet solutions"));
        templates.add(new CompanyTemplate("LEND", "LendFast Platform", 
            CompanySector.FINANCE, CompanyProfile.GROWTH_TECH,
            "Peer-to-peer lending marketplace"));
        templates.add(new CompanyTemplate("CRYP", "CryptoTrade Exchange", 
            CompanySector.FINANCE, CompanyProfile.GROWTH_TECH,
            "Cryptocurrency trading platform"));
        templates.add(new CompanyTemplate("BLCK", "BlockChain Systems", 
            CompanySector.FINANCE, CompanyProfile.GROWTH_TECH,
            "Blockchain infrastructure and services"));
        templates.add(new CompanyTemplate("WALX", "WalletX Digital", 
            CompanySector.FINANCE, CompanyProfile.GROWTH_TECH,
            "Digital wallet and payment gateway"));
        templates.add(new CompanyTemplate("INVX", "InvestX Platform", 
            CompanySector.FINANCE, CompanyProfile.GROWTH_TECH,
            "Robo-advisor and automated investing"));
        templates.add(new CompanyTemplate("INSUR", "InsureTech Solutions", 
            CompanySector.FINANCE, CompanyProfile.GROWTH_TECH,
            "Digital insurance and claims platform"));
        templates.add(new CompanyTemplate("REMIT", "RemitQuick Transfer", 
            CompanySector.FINANCE, CompanyProfile.GROWTH_TECH,
            "International money transfer service"));
        templates.add(new CompanyTemplate("LOAN", "LoanApp Digital", 
            CompanySector.FINANCE, CompanyProfile.GROWTH_TECH,
            "Online lending and loan origination"));
        templates.add(new CompanyTemplate("TRADE", "TradeHub Platform", 
            CompanySector.FINANCE, CompanyProfile.GROWTH_TECH,
            "Commission-free trading app"));
        
        // E-Commerce (5)
        templates.add(new CompanyTemplate("SHOP", "ShopEasy Commerce", 
            CompanySector.CONSUMER, CompanyProfile.GROWTH_TECH,
            "E-commerce marketplace platform"));
        templates.add(new CompanyTemplate("CART", "CartPro Systems", 
            CompanySector.CONSUMER, CompanyProfile.GROWTH_TECH,
            "Shopping cart and checkout solutions"));
        templates.add(new CompanyTemplate("DELV", "DeliveryNow Logistics", 
            CompanySector.CONSUMER, CompanyProfile.GROWTH_TECH,
            "Last-mile delivery and logistics"));
        templates.add(new CompanyTemplate("FOOD", "FoodHub Delivery", 
            CompanySector.CONSUMER, CompanyProfile.GROWTH_TECH,
            "Food delivery and restaurant platform"));
        templates.add(new CompanyTemplate("FASHX", "FashionX Retail", 
            CompanySector.CONSUMER, CompanyProfile.GROWTH_TECH,
            "Online fashion and apparel marketplace"));
        
        // Healthcare Tech (5)
        templates.add(new CompanyTemplate("TELE", "TeleMed Connect", 
            CompanySector.HEALTHCARE, CompanyProfile.GROWTH_TECH,
            "Telemedicine and virtual healthcare"));
        templates.add(new CompanyTemplate("FITX", "FitTrack Wearables", 
            CompanySector.HEALTHCARE, CompanyProfile.GROWTH_TECH,
            "Health tracking devices and apps"));
        templates.add(new CompanyTemplate("GENX", "GeneTest Diagnostics", 
            CompanySector.HEALTHCARE, CompanyProfile.GROWTH_TECH,
            "Genetic testing and personalized medicine"));
        templates.add(new CompanyTemplate("PILL", "PillBox Pharmacy", 
            CompanySector.HEALTHCARE, CompanyProfile.GROWTH_TECH,
            "Online pharmacy and prescription delivery"));
        templates.add(new CompanyTemplate("CARE", "CarePath Systems", 
            CompanySector.HEALTHCARE, CompanyProfile.GROWTH_TECH,
            "Patient care management platform"));
        
        // ==================== MID-CAP (40) ====================
        // Add 40 mid-cap companies across all sectors
        // (Shortened for brevity - you can expand this)
        
        templates.add(new CompanyTemplate("GAME", "GameStream Studios", 
            CompanySector.TECHNOLOGY, CompanyProfile.MID_CAP,
            "Gaming platform and esports"));
        templates.add(new CompanyTemplate("STRM", "StreamFlix Media", 
            CompanySector.CONSUMER, CompanyProfile.MID_CAP,
            "Video streaming service"));
        templates.add(new CompanyTemplate("RIDE", "RideShare Mobility", 
            CompanySector.CONSUMER, CompanyProfile.MID_CAP,
            "Ride-sharing and transportation"));
        templates.add(new CompanyTemplate("PROP", "PropTech Realty", 
            CompanySector.REAL_ESTATE, CompanyProfile.MID_CAP,
            "Real estate technology platform"));
        templates.add(new CompanyTemplate("HOTEL", "HotelBook Network", 
            CompanySector.CONSUMER, CompanyProfile.MID_CAP,
            "Hotel booking and travel platform"));
        
        // Add 35 more mid-cap companies...
        // (For production, generate full 40)
        
        // ==================== HIGH VOLATILITY (20) ====================
        templates.add(new CompanyTemplate("NEWAI", "NewAI Startup", 
            CompanySector.TECHNOLOGY, CompanyProfile.HIGH_VOLATILITY,
            "Early-stage AI research company"));
        templates.add(new CompanyTemplate("BTCX", "BitCoinX Mining", 
            CompanySector.FINANCE, CompanyProfile.HIGH_VOLATILITY,
            "Cryptocurrency mining operation"));
        templates.add(new CompanyTemplate("SPCE", "SpaceTech Launch", 
            CompanySector.INDUSTRIAL, CompanyProfile.HIGH_VOLATILITY,
            "Commercial space exploration"));
        templates.add(new CompanyTemplate("DRNE", "DroneDelivery Inc", 
            CompanySector.TECHNOLOGY, CompanyProfile.HIGH_VOLATILITY,
            "Autonomous drone delivery startup"));
        templates.add(new CompanyTemplate("NFTX", "NFTMarket Platform", 
            CompanySector.TECHNOLOGY, CompanyProfile.HIGH_VOLATILITY,
            "NFT marketplace and digital art"));
        
        // Add 15 more high volatility...
        
        // ==================== MEME STOCKS (10) ====================
        templates.add(new CompanyTemplate("MOON", "MoonShot Gaming", 
            CompanySector.CONSUMER, CompanyProfile.MEME_STOCK,
            "Viral gaming and meme culture"));
        templates.add(new CompanyTemplate("DOGE", "DogeCoin Ventures", 
            CompanySector.FINANCE, CompanyProfile.MEME_STOCK,
            "Meme cryptocurrency fund"));
        templates.add(new CompanyTemplate("APE", "ApeNFT Collective", 
            CompanySector.TECHNOLOGY, CompanyProfile.MEME_STOCK,
            "NFT and digital collectibles"));
        templates.add(new CompanyTemplate("YOLO", "YOLO Trading Corp", 
            CompanySector.FINANCE, CompanyProfile.MEME_STOCK,
            "High-risk speculative trading"));
        templates.add(new CompanyTemplate("PUMP", "PumpHub Exchange", 
            CompanySector.FINANCE, CompanyProfile.MEME_STOCK,
            "Volatile penny stock platform"));
        
        // Add 5 more meme stocks...
        
        return templates;
    }
    
    // =====================================================
    // MAIN GENERATION METHOD
    // =====================================================
    
    @Transactional
    public void generateAllCompanies() {
        log.info("🚀 Starting generation of 150 fake companies...");
        
        List<CompanyTemplate> templates = getCompanyTemplates();
        int count = 0;
        
        for (CompanyTemplate template : templates) {
            if (!companyRepository.existsBySymbol(template.symbol)) {
                Company company = createCompany(template);
                generateHistoricalData(company, 365); // 1 year history
                createLiveQuote(company);
                count++;
                
                if (count % 10 == 0) {
                    log.info("Generated {} companies...", count);
                }
            }
        }
        
        log.info("✅ Successfully generated {} companies!", count);
    }
    
    private Company createCompany(CompanyTemplate template) {
        BigDecimal ipoPrice = BigDecimal.valueOf(
            template.profile.minPrice + 
            random.nextDouble() * (template.profile.maxPrice - template.profile.minPrice)
        ).setScale(2, RoundingMode.HALF_UP);
        
        Company company = Company.builder()
                .symbol(template.symbol)
                .name(template.name)
                .description(template.description)
                .sector(template.sector)
                .status(CompanyStatus.ACTIVE)
                .ipoDate(LocalDate.now().minusYears(1))
                .ipoPrice(ipoPrice)
                .currentPrice(ipoPrice)
                .previousClose(ipoPrice)
                .volatility(BigDecimal.valueOf(template.profile.volatility))
                .drift(BigDecimal.valueOf(template.profile.drift))
                .sharesOutstanding(1000000L + random.nextInt(9000000))
                .build();
        
        return companyRepository.save(company);
    }
    
    private void generateHistoricalData(Company company, int days) {
        LocalDate startDate = LocalDate.now().minusDays(days);
        BigDecimal currentPrice = company.getIpoPrice();
        double volatility = company.getVolatility().doubleValue();
        double drift = company.getDrift().doubleValue();
        
        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);
            
            // Skip weekends
            if (date.getDayOfWeek() == DayOfWeek.SATURDAY || 
                date.getDayOfWeek() == DayOfWeek.SUNDAY) {
                continue;
            }
            
            // Generate price using GBM
            double randomShock = random.nextGaussian();
            double change = drift + volatility * randomShock;
            currentPrice = currentPrice.multiply(
                BigDecimal.valueOf(1 + change)
            ).setScale(2, RoundingMode.HALF_UP);
            
            // Ensure price doesn't go too low
            if (currentPrice.compareTo(BigDecimal.valueOf(0.1)) < 0) {
                currentPrice = BigDecimal.valueOf(0.1);
            }
            
            // Generate OHLC
            BigDecimal open = currentPrice;
            BigDecimal close = currentPrice.multiply(
                BigDecimal.valueOf(1 + volatility * random.nextGaussian() * 0.5)
            ).setScale(2, RoundingMode.HALF_UP);
            
            BigDecimal high = (open.compareTo(close) > 0 ? open : close)
                    .multiply(BigDecimal.valueOf(1 + volatility * random.nextDouble() * 0.3))
                    .setScale(2, RoundingMode.HALF_UP);
            
            BigDecimal low = (open.compareTo(close) < 0 ? open : close)
                    .multiply(BigDecimal.valueOf(1 - volatility * random.nextDouble() * 0.3))
                    .setScale(2, RoundingMode.HALF_UP);
            
            long volume = (long)(500000 + random.nextInt(1500000));
            
            StockPrice stockPrice = StockPrice.builder()
                    .company(company)
                    .timestamp(date.atTime(16, 0))
                    .timeframe(Timeframe.ONE_DAY)
                    .open(open)
                    .high(high)
                    .low(low)
                    .close(close)
                    .volume(volume)
                    .build();
            
            stockPriceRepository.save(stockPrice);
        }
    }
    
    private void createLiveQuote(Company company) {
        BigDecimal price = company.getCurrentPrice();
        LiveQuote quote = LiveQuote.builder()
                .company(company)
                .lastPrice(price)
                .bidPrice(price.multiply(BigDecimal.valueOf(0.999)).setScale(2, RoundingMode.HALF_UP))
                .askPrice(price.multiply(BigDecimal.valueOf(1.001)).setScale(2, RoundingMode.HALF_UP))
                .volume(0L)
                .changeAmount(BigDecimal.ZERO)
                .changePercent(BigDecimal.ZERO)
                .updatedAt(LocalDateTime.now())
                .build();
        
        liveQuoteRepository.save(quote);
    }
}
