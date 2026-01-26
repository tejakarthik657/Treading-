package com.tradingplatform.repository;

import com.tradingplatform.model.entity.TradingAlgorithm;
import com.tradingplatform.model.enums.AlgorithmCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TradingAlgorithmRepository extends JpaRepository<TradingAlgorithm, Long> {
    
    @Query("SELECT ta FROM TradingAlgorithm ta WHERE ta.isActive = true AND ta.isPublic = true")
    List<TradingAlgorithm> findAllPublicActive();
    
    List<TradingAlgorithm> findByCategory(AlgorithmCategory category);
    
    @Query("SELECT ta FROM TradingAlgorithm ta WHERE ta.category = :category AND ta.isActive = true AND ta.isPublic = true")
    List<TradingAlgorithm> findByCategoryPublicActive(@Param("category") AlgorithmCategory category);
    
    @Query("SELECT ta FROM TradingAlgorithm ta WHERE ta.isActive = true ORDER BY ta.winRatePercent DESC")
    List<TradingAlgorithm> findTopPerformingAlgorithms();
}
