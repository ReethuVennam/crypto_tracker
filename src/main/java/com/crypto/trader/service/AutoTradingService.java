package com.crypto.trader.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class AutoTradingService {

    private static final Logger logger = LogManager.getLogger(AutoTradingService.class);

    @Autowired
    private TradingService tradingService;

    @Autowired
    private CryptoPriceService cryptoPriceService;

    @Autowired
    private PortfolioAnalyticsService portfolioAnalyticsService;

    private BigDecimal autoBuyThreshold = new BigDecimal("0.05"); // 5% drop triggers auto-buy
    private BigDecimal autoBuyAmount = new BigDecimal("0.01"); // Buy 0.01 BTC equivalent
    private boolean autoBuyEnabled = false;

    // Rebalancing targets (BTC: 50%, ETH: 30%, Others: 20%)
    private BigDecimal btcTargetWeight = new BigDecimal("0.5");
    private BigDecimal ethTargetWeight = new BigDecimal("0.3");
    private BigDecimal othersTargetWeight = new BigDecimal("0.2");
    private boolean autoRebalanceEnabled = false;

    public void setAutoBuyThreshold(BigDecimal threshold) {
        this.autoBuyThreshold = threshold;
        logger.info("Auto-buy threshold set to {}%", threshold.multiply(BigDecimal.valueOf(100)));
    }

    public void setAutoBuyAmount(BigDecimal amount) {
        this.autoBuyAmount = amount;
        logger.info("Auto-buy amount set to {}", amount);
    }

    public void enableAutoBuy(boolean enabled) {
        this.autoBuyEnabled = enabled;
        logger.info("Auto-buy {}", enabled ? "enabled" : "disabled");
    }

    public void enableAutoRebalance(boolean enabled) {
        this.autoRebalanceEnabled = enabled;
        logger.info("Auto-rebalance {}", enabled ? "enabled" : "disabled");
    }

    @Scheduled(fixedRate = 300000) // Check every 5 minutes
    public void checkAutoBuyConditions() {
        if (!autoBuyEnabled) return;

        try {
            // Check for BTC price drops
            BigDecimal btcChangePercent = cryptoPriceService.getPriceChangePercent24h("BTC");

            if (btcChangePercent.compareTo(autoBuyThreshold.negate()) <= 0) {
                logger.info("Auto-buy triggered: BTC dropped {}%", btcChangePercent);
                boolean success = tradingService.buyCrypto("BTC", autoBuyAmount);
                if (success) {
                    logger.info("✅ Auto-bought {} BTC", autoBuyAmount);
                } else {
                    logger.error("❌ Auto-buy failed for BTC");
                }
            }
        } catch (Exception e) {
            logger.error("Error in auto-buy check: {}", e.getMessage());
        }
    }

    @Scheduled(fixedRate = 3600000) // Check every hour
    public void checkAutoRebalance() {
        if (!autoRebalanceEnabled) return;

        try {
            BigDecimal totalValue = portfolioAnalyticsService.getTotalPortfolioValue();
            if (totalValue.compareTo(BigDecimal.ZERO) == 0) return;

            // Get current weights
            var portfolio = tradingService.getPortfolio();
            BigDecimal btcValue = BigDecimal.ZERO;
            BigDecimal ethValue = BigDecimal.ZERO;
            BigDecimal othersValue = BigDecimal.ZERO;

            for (var p : portfolio) {
                if ("BTC".equals(p.getSymbol())) {
                    btcValue = p.getCurrentValue();
                } else if ("ETH".equals(p.getSymbol())) {
                    ethValue = p.getCurrentValue();
                } else {
                    othersValue = othersValue.add(p.getCurrentValue());
                }
            }

            BigDecimal btcWeight = btcValue.divide(totalValue, 4, RoundingMode.HALF_UP);
            BigDecimal ethWeight = ethValue.divide(totalValue, 4, RoundingMode.HALF_UP);
            BigDecimal othersWeight = othersValue.divide(totalValue, 4, RoundingMode.HALF_UP);

            // Rebalance if deviation > 5%
            BigDecimal threshold = new BigDecimal("0.05");

            if (btcWeight.subtract(btcTargetWeight).abs().compareTo(threshold) > 0 ||
                ethWeight.subtract(ethTargetWeight).abs().compareTo(threshold) > 0) {

                logger.info("Rebalancing triggered. Current weights - BTC: {}%, ETH: {}%, Others: {}%",
                    btcWeight.multiply(BigDecimal.valueOf(100)),
                    ethWeight.multiply(BigDecimal.valueOf(100)),
                    othersWeight.multiply(BigDecimal.valueOf(100)));

                performRebalance(btcValue, ethValue, othersValue, totalValue);
            }

        } catch (Exception e) {
            logger.error("Error in auto-rebalance check: {}", e.getMessage());
        }
    }

    private void performRebalance(BigDecimal btcValue, BigDecimal ethValue, BigDecimal othersValue, BigDecimal totalValue) {
        try {
            BigDecimal targetBtcValue = totalValue.multiply(btcTargetWeight);
            BigDecimal targetEthValue = totalValue.multiply(ethTargetWeight);

            BigDecimal btcAdjustment = targetBtcValue.subtract(btcValue);
            BigDecimal ethAdjustment = targetEthValue.subtract(ethValue);

            // For simplicity, only adjust BTC and ETH, assume others stay the same
            BigDecimal btcPrice = cryptoPriceService.getCurrentPrice("BTC");
            BigDecimal ethPrice = cryptoPriceService.getCurrentPrice("ETH");

            if (btcAdjustment.compareTo(BigDecimal.ZERO) > 0 && btcPrice.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal btcQuantity = btcAdjustment.divide(btcPrice, 8, RoundingMode.HALF_UP);
                tradingService.buyCrypto("BTC", btcQuantity);
                logger.info("Rebalance: Bought {} BTC", btcQuantity);
            } else if (btcAdjustment.compareTo(BigDecimal.ZERO) < 0 && btcPrice.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal btcQuantity = btcAdjustment.abs().divide(btcPrice, 8, RoundingMode.HALF_UP);
                tradingService.sellCrypto("BTC", btcQuantity);
                logger.info("Rebalance: Sold {} BTC", btcQuantity);
            }

            if (ethAdjustment.compareTo(BigDecimal.ZERO) > 0 && ethPrice.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal ethQuantity = ethAdjustment.divide(ethPrice, 8, RoundingMode.HALF_UP);
                tradingService.buyCrypto("ETH", ethQuantity);
                logger.info("Rebalance: Bought {} ETH", ethQuantity);
            } else if (ethAdjustment.compareTo(BigDecimal.ZERO) < 0 && ethPrice.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal ethQuantity = ethAdjustment.abs().divide(ethPrice, 8, RoundingMode.HALF_UP);
                tradingService.sellCrypto("ETH", ethQuantity);
                logger.info("Rebalance: Sold {} ETH", ethQuantity);
            }

        } catch (Exception e) {
            logger.error("Error performing rebalance: {}", e.getMessage());
        }
    }

    public boolean isAutoBuyEnabled() {
        return autoBuyEnabled;
    }

    public boolean isAutoRebalanceEnabled() {
        return autoRebalanceEnabled;
    }

    public BigDecimal getAutoBuyThreshold() {
        return autoBuyThreshold;
    }

    public BigDecimal getAutoBuyAmount() {
        return autoBuyAmount;
    }
}