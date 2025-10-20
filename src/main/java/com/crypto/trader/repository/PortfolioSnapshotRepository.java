package com.crypto.trader.repository;

import com.crypto.trader.entity.PortfolioSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PortfolioSnapshotRepository extends JpaRepository<PortfolioSnapshot, Long> {

    List<PortfolioSnapshot> findAllByOrderBySnapshotDateDesc();

    @Query("SELECT ps FROM PortfolioSnapshot ps WHERE ps.snapshotDate >= :since ORDER BY ps.snapshotDate DESC")
    List<PortfolioSnapshot> findBySnapshotDateSince(LocalDateTime since);

    @Query("SELECT ps FROM PortfolioSnapshot ps ORDER BY ps.snapshotDate DESC LIMIT 1")
    PortfolioSnapshot findLatestSnapshot();
}