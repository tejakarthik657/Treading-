package com.tradingplatform.repository;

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


import com.tradingplatform.model.entity.*;
import com.tradingplatform.model.enums.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StockPriceRepository extends JpaRepository<StockPrice, UUID> {
    List<StockPrice> findTop100ByCompanyOrderByTimestampDesc(Company company);
    
    List<StockPrice> findByCompanyAndTimeframeOrderByTimestampDesc(
            Company company, 
            Timeframe timeframe, 
            Pageable pageable
    );
    
    List<StockPrice> findByCompanyAndTimestampBetweenOrderByTimestampAsc(
            Company company,
            LocalDateTime start,
            LocalDateTime end
    );
}
