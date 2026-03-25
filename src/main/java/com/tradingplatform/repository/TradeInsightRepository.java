package com.tradingplatform.repository;

import com.tradingplatform.model.entity.*;
import com.tradingplatform.model.enums.*;
import com.tradingplatform.model.dto.request.*;
import com.tradingplatform.model.dto.response.*;
import com.tradingplatform.repository.*;
import com.tradingplatform.service.*;
import com.tradingplatform.security.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.security.core.Authentication;
import jakarta.validation.Valid;
import java.util.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.stream.Collectors;


import com.tradingplatform.model.entity.TradeInsight;
import com.tradingplatform.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface TradeInsightRepository extends JpaRepository<TradeInsight, UUID> {
    List<TradeInsight> findByUserOrderByCreatedAtDesc(User user);
    List<TradeInsight> findByUserAndType(User user, String type);
    List<TradeInsight> findByUserAndCreatedAtAfter(User user, LocalDateTime after);
    Long countByUserAndIsReadFalse(User user);
}
