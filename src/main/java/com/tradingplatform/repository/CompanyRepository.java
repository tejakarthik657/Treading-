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


import com.tradingplatform.model.entity.Company;
import com.tradingplatform.model.enums.CompanyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CompanyRepository extends JpaRepository<Company, UUID> {
    Optional<Company> findBySymbol(String symbol);
    List<Company> findByStatus(CompanyStatus status);
    Page<Company> findByStatus(CompanyStatus status, Pageable pageable);
    Page<Company> findByStatusAndSector(CompanyStatus status, String sector, Pageable pageable);
    Page<Company> findBySectorAndStatus(com.tradingplatform.model.enums.CompanySector sector, CompanyStatus status, Pageable pageable);
    Page<Company> findByNameContainingIgnoreCaseOrSymbolContainingIgnoreCase(String name, String symbol, Pageable pageable);
    Boolean existsBySymbol(String symbol);
    Long countByStatus(CompanyStatus status);
    List<Company> findTop10ByStatusOrderByVolumeDesc(CompanyStatus status);
    
    @org.springframework.data.jpa.repository.Query("SELECT c.sector, COUNT(c), AVG(c.changePercent) FROM Company c WHERE c.status = 'ACTIVE' GROUP BY c.sector")
    List<Object[]> getSectorPerformance();
}
