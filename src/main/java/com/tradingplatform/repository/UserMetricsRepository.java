package com.tradingplatform.repository;

import com.tradingplatform.model.entity.UserMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserMetricsRepository extends JpaRepository<UserMetrics, Long> {
    
    Optional<UserMetrics> findByUserIdAndMetricDate(Long userId, LocalDate date);
    
    @Query("SELECT um FROM UserMetrics um WHERE um.user.id = :userId ORDER BY um.metricDate DESC")
    List<UserMetrics> findByUserIdOrderByDateDesc(@Param("userId") Long userId);
    
    @Query("SELECT um FROM UserMetrics um WHERE um.user.id = :userId AND um.metricDate BETWEEN :startDate AND :endDate ORDER BY um.metricDate DESC")
    List<UserMetrics> findByUserIdAndDateRange(@Param("userId") Long userId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
