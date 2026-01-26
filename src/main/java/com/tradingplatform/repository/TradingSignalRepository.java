package com.tradingplatform.repository;

import com.tradingplatform.model.entity.TradingSignal;
import com.tradingplatform.model.enums.SignalType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TradingSignalRepository extends JpaRepository<TradingSignal, Long> {
    
    @Query("SELECT ts FROM TradingSignal ts WHERE ts.company.id = :companyId ORDER BY ts.createdAt DESC")
    List<TradingSignal> findByCompanyIdOrderByDateDesc(@Param("companyId") Long companyId);
    
    @Query("SELECT ts FROM TradingSignal ts WHERE ts.algorithm.id = :algorithmId ORDER BY ts.createdAt DESC")
    List<TradingSignal> findByAlgorithmId(@Param("algorithmId") Long algorithmId);
    
    @Query("SELECT ts FROM TradingSignal ts WHERE ts.algorithm.id = :algorithmId AND ts.company.id = :companyId ORDER BY ts.createdAt DESC")
    List<TradingSignal> findByAlgorithmIdAndCompanyId(@Param("algorithmId") Long algorithmId, @Param("companyId") Long companyId);
    
    List<TradingSignal> findBySignalType(SignalType signalType);
    
    @Query("SELECT ts FROM TradingSignal ts WHERE ts.createdAt >= :fromDate ORDER BY ts.createdAt DESC")
    List<TradingSignal> findRecentSignals(@Param("fromDate") LocalDateTime fromDate);
    
    @Query("SELECT ts FROM TradingSignal ts WHERE ts.confidenceScore >= :minConfidence ORDER BY ts.confidenceScore DESC")
    List<TradingSignal> findHighConfidenceSignals(@Param("minConfidence") java.math.BigDecimal minConfidence);
}
