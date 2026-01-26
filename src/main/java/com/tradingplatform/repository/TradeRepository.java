package com.tradingplatform.repository;

import com.tradingplatform.model.entity.Trade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TradeRepository extends JpaRepository<Trade, Long> {
    
    List<Trade> findByUserId(Long userId);
    
    List<Trade> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    @Query("SELECT t FROM Trade t WHERE t.user.id = :userId AND t.isOpen = true")
    List<Trade> findOpenTradesByUserId(@Param("userId") Long userId);
    
    @Query("SELECT t FROM Trade t WHERE t.user.id = :userId AND t.isOpen = false")
    List<Trade> findClosedTradesByUserId(@Param("userId") Long userId);
    
    @Query("SELECT t FROM Trade t WHERE t.user.id = :userId AND t.createdAt BETWEEN :startDate AND :endDate ORDER BY t.createdAt DESC")
    List<Trade> findTradesByDateRange(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(t) FROM Trade t WHERE t.user.id = :userId AND t.isOpen = true")
    Long countOpenTrades(@Param("userId") Long userId);
}
