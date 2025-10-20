package com.crypto.trader.repository;

import com.crypto.trader.entity.CryptoMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CryptoMasterRepository extends JpaRepository<CryptoMaster, Long> {
    
    Optional<CryptoMaster> findBySymbol(String symbol);
    
    boolean existsBySymbol(String symbol);
}

