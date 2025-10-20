package com.crypto.trader.service;

import com.crypto.trader.entity.PortfolioSnapshot;
import com.crypto.trader.repository.PortfolioSnapshotRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PortfolioSnapshotService {

    private static final Logger logger = LogManager.getLogger(PortfolioSnapshotService.class);

    @Autowired
    private PortfolioSnapshotRepository snapshotRepository;

    @Autowired
    private PortfolioAnalyticsService portfolioAnalyticsService;

    @Scheduled(cron = "0 0 0 * * ?") // Daily at midnight
    public void createDailySnapshot() {
        try {
            var totalValue = portfolioAnalyticsService.getTotalPortfolioValue();
            var totalPnL = portfolioAnalyticsService.getTotalPortfolioPnL();
            var totalPnLPercent = portfolioAnalyticsService.getTotalPortfolioPnLPercent();

            PortfolioSnapshot snapshot = new PortfolioSnapshot(totalValue, totalPnL, totalPnLPercent);
            snapshotRepository.save(snapshot);

            logger.info("Created daily portfolio snapshot: Value=${}, P&L=${} ({})%",
                totalValue, totalPnL, totalPnLPercent);
        } catch (Exception e) {
            logger.error("Error creating daily portfolio snapshot: {}", e.getMessage());
        }
    }

    public List<PortfolioSnapshot> getPortfolioHistory() {
        return snapshotRepository.findAllByOrderBySnapshotDateDesc();
    }

    public List<PortfolioSnapshot> getPortfolioHistorySinceDays(int days) {
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        return snapshotRepository.findBySnapshotDateSince(since);
    }

    public PortfolioSnapshot getLatestSnapshot() {
        return snapshotRepository.findLatestSnapshot();
    }

    public void createManualSnapshot() {
        createDailySnapshot();
    }
}