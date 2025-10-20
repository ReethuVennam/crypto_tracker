package com.crypto.trader.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.crypto.trader.entity.PriceAlert;
import com.crypto.trader.repository.PriceAlertRepository;

@Service
public class AlertService {

    private static final Logger logger = LogManager.getLogger(AlertService.class);

    @Autowired
    private PriceAlertRepository priceAlertRepository;

    @Autowired
    private CryptoPriceService cryptoPriceService;

    public void createPriceAlert(String symbol, String alertType, BigDecimal targetPrice) {
        PriceAlert alert = new PriceAlert(symbol.toUpperCase(), alertType.toUpperCase(), targetPrice);
        priceAlertRepository.save(alert);
        logger.info("Created price alert for {} {} ${}", symbol, alertType, targetPrice);
    }

    public List<PriceAlert> getActiveAlerts() {
        return priceAlertRepository.findByIsActiveTrue();
    }

    public void deleteAlert(Long alertId) {
        priceAlertRepository.deleteById(alertId);
        logger.info("Deleted price alert with ID: {}", alertId);
    }

    @Scheduled(fixedRate = 60000) // Check every minute
    public void checkPriceAlerts() {
        List<PriceAlert> activeAlerts = getActiveAlerts();

        for (PriceAlert alert : activeAlerts) {
            try {
                BigDecimal currentPrice = cryptoPriceService.getCurrentPrice(alert.getSymbol());

                if (currentPrice.compareTo(BigDecimal.ZERO) <= 0) {
                    continue; // Skip if price not available
                }

                boolean triggered = false;

                if ("ABOVE".equals(alert.getAlertType()) && currentPrice.compareTo(alert.getTargetPrice()) >= 0) {
                    triggered = true;
                    logger.info("🚀 ALERT: {} price ${} is ABOVE target ${}", alert.getSymbol(), currentPrice, alert.getTargetPrice());
                } else if ("BELOW".equals(alert.getAlertType()) && currentPrice.compareTo(alert.getTargetPrice()) <= 0) {
                    triggered = true;
                    logger.info("📉 ALERT: {} price ${} is BELOW target ${}", alert.getSymbol(), currentPrice, alert.getTargetPrice());
                }

                if (triggered) {
                    alert.setActive(false);
                    alert.setTriggeredAt(LocalDateTime.now());
                    priceAlertRepository.save(alert);
                }

            } catch (Exception e) {
                logger.error("Error checking alert for {}: {}", alert.getSymbol(), e.getMessage());
            }
        }
    }
}