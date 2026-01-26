package com.tradingplatform.repository;

import com.tradingplatform.model.entity.LiveQuote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LiveQuoteRepository extends JpaRepository<LiveQuote, Long> {
    
    Optional<LiveQuote> findByCompanyId(Long companyId);
    
    Optional<LiveQuote> findByCompanySymbol(String symbol);
}
