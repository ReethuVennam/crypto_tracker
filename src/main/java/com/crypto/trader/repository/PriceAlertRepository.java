package com.crypto.trader.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.crypto.trader.entity.PriceAlert;

@Repository
public interface PriceAlertRepository extends JpaRepository<PriceAlert, Long> {

    List<PriceAlert> findByIsActiveTrue();

    List<PriceAlert> findBySymbolAndIsActiveTrue(String symbol);
}