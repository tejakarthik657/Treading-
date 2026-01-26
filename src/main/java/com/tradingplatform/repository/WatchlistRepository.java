package com.tradingplatform.repository;

import com.tradingplatform.model.entity.Watchlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WatchlistRepository extends JpaRepository<Watchlist, Long> {
    
    List<Watchlist> findByUserId(Long userId);
    
    Optional<Watchlist> findByIdAndUserId(Long id, Long userId);
}
