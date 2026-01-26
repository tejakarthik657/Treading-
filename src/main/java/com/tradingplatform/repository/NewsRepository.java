package com.tradingplatform.repository;

import com.tradingplatform.model.entity.News;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NewsRepository extends JpaRepository<News, Long> {
    
    @Query("SELECT n FROM News n WHERE n.company.id = :companyId ORDER BY n.publishedDate DESC")
    List<News> findByCompanyIdOrderByDateDesc(@Param("companyId") Long companyId);
    
    @Query("SELECT n FROM News n ORDER BY n.publishedDate DESC LIMIT :limit")
    List<News> findLatestNews(@Param("limit") Integer limit);
    
    List<News> findBySentiment(String sentiment);
}
