package com.tradingplatform.repository;

import com.tradingplatform.model.entity.TradeInsight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TradeInsightRepository extends JpaRepository<TradeInsight, Long> {
    
    @Query("SELECT ti FROM TradeInsight ti WHERE ti.isPublished = true ORDER BY ti.createdAt DESC")
    List<TradeInsight> findAllPublished();
    
    List<TradeInsight> findByInsightType(String insightType);
    
    @Query("SELECT ti FROM TradeInsight ti WHERE ti.isPublished = true ORDER BY ti.priority DESC, ti.createdAt DESC")
    List<TradeInsight> findFeaturedInsights();
}
