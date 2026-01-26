package com.tradingplatform.repository;

import com.tradingplatform.model.entity.StockPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StockPriceRepository extends JpaRepository<StockPrice, Long> {
    
    @Query("SELECT sp FROM StockPrice sp WHERE sp.company.id = :companyId AND sp.priceDate BETWEEN :startDate AND :endDate ORDER BY sp.priceDate DESC")
    List<StockPrice> findByCompanyAndDateRange(@Param("companyId") Long companyId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    List<StockPrice> findByCompanyIdOrderByPriceDateDesc(Long companyId);
    
    StockPrice findTopByCompanyIdOrderByPriceDateDesc(Long companyId);
}
