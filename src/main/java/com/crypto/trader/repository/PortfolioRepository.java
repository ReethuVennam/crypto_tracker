package com.crypto.trader.repository;

import com.crypto.trader.entity.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {
    
    Optional<Portfolio> findBySymbol(String symbol);
    
    boolean existsBySymbol(String symbol);
}
