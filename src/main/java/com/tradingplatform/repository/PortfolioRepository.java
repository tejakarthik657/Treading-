package com.tradingplatform.repository;

import com.tradingplatform.model.entity.PortfolioHolding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioRepository extends JpaRepository<PortfolioHolding, Long> {
    
    List<PortfolioHolding> findByUserId(Long userId);
    
    Optional<PortfolioHolding> findByUserIdAndCompanyId(Long userId, Long companyId);
    
    @Query("SELECT COUNT(ph) FROM PortfolioHolding ph WHERE ph.user.id = :userId AND ph.quantity > 0")
    Long countActiveHoldingsByUserId(@Param("userId") Long userId);
    
    @Query("SELECT SUM(ph.totalValue) FROM PortfolioHolding ph WHERE ph.user.id = :userId")
    java.math.BigDecimal getTotalPortfolioValue(@Param("userId") Long userId);
}
