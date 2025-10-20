package com.crypto.trader.service;

import com.crypto.trader.entity.Achievement;
import com.crypto.trader.entity.Portfolio;
import com.crypto.trader.entity.Transaction;
import com.crypto.trader.repository.AchievementRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GamificationService {

    private static final Logger logger = LogManager.getLogger(GamificationService.class);

    @Autowired
    private AchievementRepository achievementRepository;

    @Autowired
    private TradingService tradingService;

    @Autowired
    private PortfolioAnalyticsService portfolioAnalyticsService;

    // Achievement definitions
    private static final Map<String, AchievementDefinition> ACHIEVEMENT_DEFINITIONS = new HashMap<>();

    static {
        ACHIEVEMENT_DEFINITIONS.put("FIRST_TRADE", new AchievementDefinition(
            "First Trade", "Made your first cryptocurrency trade", "🎯", 10));
        ACHIEVEMENT_DEFINITIONS.put("BIG_WINNER", new AchievementDefinition(
            "Big Winner", "Achieved 50%+ profit on a single trade", "💰", 50));
        ACHIEVEMENT_DEFINITIONS.put("CONSISTENT_TRADER", new AchievementDefinition(
            "Consistent Trader", "Completed 10 successful trades", "📈", 25));
        ACHIEVEMENT_DEFINITIONS.put("DIVERSIFIED_PORTFOLIO", new AchievementDefinition(
            "Diversified Portfolio", "Hold 5 or more different cryptocurrencies", "🌈", 30));
        ACHIEVEMENT_DEFINITIONS.put("WHALE_WATCHER", new AchievementDefinition(
            "Whale Watcher", "Portfolio value exceeds $10,000", "🐋", 75));
        ACHIEVEMENT_DEFINITIONS.put("DIAMOND_HANDS", new AchievementDefinition(
            "Diamond Hands", "Held a position through 20%+ drawdown", "💎", 40));
        ACHIEVEMENT_DEFINITIONS.put("PRICE_ALERT_MASTER", new AchievementDefinition(
            "Alert Master", "Set up 5 price alerts", "🔔", 20));
        ACHIEVEMENT_DEFINITIONS.put("TREND_ANALYST", new AchievementDefinition(
            "Trend Analyst", "Viewed price trends for 10 different assets", "📊", 35));
    }

    public void checkAndAwardAchievements(Long userId) {
        // For demo purposes, we'll use userId = 1 (single user system)
        // In multi-user system, this would be called with actual user ID

        checkFirstTradeAchievement(userId);
        checkBigWinnerAchievement(userId);
        checkConsistentTraderAchievement(userId);
        checkDiversifiedPortfolioAchievement(userId);
        checkWhaleWatcherAchievement(userId);
        // Add more achievement checks as needed
    }

    private void checkFirstTradeAchievement(Long userId) {
        if (!achievementRepository.existsByUserIdAndAchievementType(userId, "FIRST_TRADE")) {
            List<Transaction> transactions = tradingService.getTransactionHistory();
            if (!transactions.isEmpty()) {
                awardAchievement(userId, "FIRST_TRADE");
            }
        }
    }

    private void checkBigWinnerAchievement(Long userId) {
        if (!achievementRepository.existsByUserIdAndAchievementType(userId, "BIG_WINNER")) {
            List<Portfolio> portfolio = tradingService.getPortfolio();
            for (Portfolio p : portfolio) {
                BigDecimal pnlPercent = calculatePnLPercent(p);
                if (pnlPercent.compareTo(BigDecimal.valueOf(50)) > 0) {
                    awardAchievement(userId, "BIG_WINNER");
                    break;
                }
            }
        }
    }

    private void checkConsistentTraderAchievement(Long userId) {
        if (!achievementRepository.existsByUserIdAndAchievementType(userId, "CONSISTENT_TRADER")) {
            List<Transaction> transactions = tradingService.getTransactionHistory();
            if (transactions.size() >= 10) {
                awardAchievement(userId, "CONSISTENT_TRADER");
            }
        }
    }

    private void checkDiversifiedPortfolioAchievement(Long userId) {
        if (!achievementRepository.existsByUserIdAndAchievementType(userId, "DIVERSIFIED_PORTFOLIO")) {
            List<Portfolio> portfolio = tradingService.getPortfolio();
            if (portfolio.size() >= 5) {
                awardAchievement(userId, "DIVERSIFIED_PORTFOLIO");
            }
        }
    }

    private void checkWhaleWatcherAchievement(Long userId) {
        if (!achievementRepository.existsByUserIdAndAchievementType(userId, "WHALE_WATCHER")) {
            BigDecimal portfolioValue = portfolioAnalyticsService.getTotalPortfolioValue();
            if (portfolioValue.compareTo(BigDecimal.valueOf(10000)) > 0) {
                awardAchievement(userId, "WHALE_WATCHER");
            }
        }
    }

    private void awardAchievement(Long userId, String achievementType) {
        AchievementDefinition def = ACHIEVEMENT_DEFINITIONS.get(achievementType);
        if (def != null) {
            Achievement achievement = new Achievement(userId, achievementType,
                def.title, def.description, def.badgeIcon);
            achievement.setPoints(def.points);
            achievementRepository.save(achievement);

            logger.info("Achievement awarded: {} to user {}", achievementType, userId);
        }
    }

    private BigDecimal calculatePnLPercent(Portfolio portfolio) {
        if (portfolio.getAvgBuyPrice().compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;

        BigDecimal currentPrice = portfolio.getCurrentValue().divide(portfolio.getQuantity(), 2, BigDecimal.ROUND_HALF_UP);
        BigDecimal priceChange = currentPrice.subtract(portfolio.getAvgBuyPrice());
        return priceChange.divide(portfolio.getAvgBuyPrice(), 4, BigDecimal.ROUND_HALF_UP)
                          .multiply(BigDecimal.valueOf(100));
    }

    public List<Achievement> getUserAchievements(Long userId) {
        return achievementRepository.findByUserId(userId);
    }

    public int getUserTotalPoints(Long userId) {
        return achievementRepository.findByUserId(userId).stream()
                .mapToInt(achievement -> achievement.getPoints() != null ? achievement.getPoints() : 0)
                .sum();
    }

    public List<Map<String, Object>> getLeaderboard() {
        List<Achievement> allAchievements = achievementRepository.findAllByOrderByPointsDesc();

        // Group by user and sum points
        Map<Long, Integer> userPoints = new HashMap<>();
        Map<Long, List<Achievement>> userAchievements = new HashMap<>();

        for (Achievement achievement : allAchievements) {
            Long userId = achievement.getUserId();
            userPoints.put(userId, userPoints.getOrDefault(userId, 0) +
                (achievement.getPoints() != null ? achievement.getPoints() : 0));

            userAchievements.computeIfAbsent(userId, k -> new ArrayList<>()).add(achievement);
        }

        // Convert to leaderboard format
        return userPoints.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(10) // Top 10
                .map(entry -> {
                    Map<String, Object> userStats = new HashMap<>();
                    userStats.put("userId", entry.getKey());
                    userStats.put("totalPoints", entry.getValue());
                    userStats.put("achievementCount", userAchievements.get(entry.getKey()).size());
                    userStats.put("achievements", userAchievements.get(entry.getKey()));
                    return userStats;
                })
                .collect(Collectors.toList());
    }

    public Map<String, Object> getGamificationStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalAchievements", getUserAchievements(userId).size());
        stats.put("totalPoints", getUserTotalPoints(userId));
        stats.put("availableAchievements", ACHIEVEMENT_DEFINITIONS.size());
        stats.put("completionRate", (double) getUserAchievements(userId).size() / ACHIEVEMENT_DEFINITIONS.size() * 100);
        return stats;
    }

    // Inner class for achievement definitions
    private static class AchievementDefinition {
        String title;
        String description;
        String badgeIcon;
        int points;

        AchievementDefinition(String title, String description, String badgeIcon, int points) {
            this.title = title;
            this.description = description;
            this.badgeIcon = badgeIcon;
            this.points = points;
        }
    }
}