package com.tradingplatform.repository;

import com.tradingplatform.model.entity.Company;
import com.tradingplatform.model.enums.CompanySector;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    
    Optional<Company> findBySymbol(String symbol);
    
    List<Company> findBySector(CompanySector sector);
    
    @Query("SELECT c FROM Company c WHERE c.isActive = true")
    List<Company> findAllActive();
}
