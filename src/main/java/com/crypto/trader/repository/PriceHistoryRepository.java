package com.crypto.trader.repository;

import com.crypto.trader.entity.PriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {

    List<PriceHistory> findBySymbolOrderByTimestampDesc(String symbol);

    @Query("SELECT ph FROM PriceHistory ph WHERE ph.symbol = :symbol AND ph.timestamp >= :since ORDER BY ph.timestamp DESC")
    List<PriceHistory> findBySymbolSince(@Param("symbol") String symbol, @Param("since") LocalDateTime since);

    @Query("SELECT ph FROM PriceHistory ph WHERE ph.symbol = :symbol ORDER BY ph.timestamp DESC LIMIT 1")
    PriceHistory findLatestBySymbol(@Param("symbol") String symbol);
}