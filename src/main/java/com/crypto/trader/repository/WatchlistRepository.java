package com.crypto.trader.repository;

import com.crypto.trader.entity.Watchlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WatchlistRepository extends JpaRepository<Watchlist, Long> {

    Optional<Watchlist> findBySymbol(String symbol);

    boolean existsBySymbol(String symbol);
}