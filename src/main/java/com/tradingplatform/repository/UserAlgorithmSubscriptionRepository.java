package com.tradingplatform.repository;

import com.tradingplatform.model.entity.UserAlgorithmSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserAlgorithmSubscriptionRepository extends JpaRepository<UserAlgorithmSubscription, Long> {
    
    Optional<UserAlgorithmSubscription> findByUserIdAndAlgorithmId(Long userId, Long algorithmId);
    
    @Query("SELECT uas FROM UserAlgorithmSubscription uas WHERE uas.user.id = :userId AND uas.isActive = true")
    List<UserAlgorithmSubscription> findActiveSubscriptionsByUserId(@Param("userId") Long userId);
    
    @Query("SELECT uas FROM UserAlgorithmSubscription uas WHERE uas.algorithm.id = :algorithmId AND uas.isActive = true")
    List<UserAlgorithmSubscription> findActiveSubscribersByAlgorithmId(@Param("algorithmId") Long algorithmId);
    
    Long countByAlgorithmIdAndIsActiveTrue(Long algorithmId);
}
