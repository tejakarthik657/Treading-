package com.tradingplatform.repository;

import com.tradingplatform.model.entity.PortfolioSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PortfolioSnapshotRepository extends JpaRepository<PortfolioSnapshot, Long> {
    
    @Query("SELECT ps FROM PortfolioSnapshot ps WHERE ps.userId = :userId ORDER BY ps.snapshotDate DESC")
    List<PortfolioSnapshot> findByUserIdOrderByDateDesc(@Param("userId") Long userId);
    
    @Query("SELECT ps FROM PortfolioSnapshot ps WHERE ps.userId = :userId AND ps.snapshotDate BETWEEN :startDate AND :endDate ORDER BY ps.snapshotDate DESC")
    List<PortfolioSnapshot> findByUserIdAndDateRange(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
