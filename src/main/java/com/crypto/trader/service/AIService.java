package com.crypto.trader.service;

import com.crypto.trader.entity.Portfolio;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AIService {

    private static final Logger logger = LogManager.getLogger(AIService.class);

    @Autowired
    private CryptoPriceService cryptoPriceService;

    @Autowired
    private TradingService tradingService;

    @Autowired
    private EnhancedCryptoService enhancedCryptoService;

    public Map<String, Object> getSentimentAnalysis(String symbol) {
        return enhancedCryptoService.getSentimentAnalysis(symbol);
    }

    public List<Map<String, Object>> getBuyRecommendations() {
        List<Portfolio> portfolio = tradingService.getPortfolio();
        List<Map<String, Object>> recommendations = new ArrayList<>();

        // Get all available cryptos
        var allCryptos = cryptoPriceService.getAllCryptos();

        for (var crypto : allCryptos) {
            String symbol = crypto.getSymbol();

            // Skip if already in portfolio
            boolean inPortfolio = portfolio.stream().anyMatch(p -> p.getSymbol().equals(symbol));
            if (inPortfolio) continue;

            Map<String, Object> analysis = analyzeCryptoForBuying(symbol);
            if (analysis != null) {
                recommendations.add(analysis);
            }
        }

        // Sort by score descending
        recommendations.sort((a, b) -> Double.compare(
            (Double) b.get("score"), (Double) a.get("score")));

        return recommendations.subList(0, Math.min(5, recommendations.size()));
    }

    private Map<String, Object> analyzeCryptoForBuying(String symbol) {
        try {
            BigDecimal currentPrice = cryptoPriceService.getCurrentPrice(symbol);
            BigDecimal priceChange24h = cryptoPriceService.getPriceChangePercent24h(symbol);

            // Simple scoring algorithm
            double score = 0.0;

            // Price momentum (24h change)
            if (priceChange24h.compareTo(BigDecimal.valueOf(5)) > 0) score += 2.0;
            else if (priceChange24h.compareTo(BigDecimal.valueOf(2)) > 0) score += 1.0;
            else if (priceChange24h.compareTo(BigDecimal.valueOf(-2)) < 0) score -= 1.0;
            else if (priceChange24h.compareTo(BigDecimal.valueOf(-5)) < 0) score -= 2.0;

            // Price level (prefer lower priced assets for beginners)
            if (currentPrice.compareTo(BigDecimal.valueOf(100)) < 0) score += 1.0;
            else if (currentPrice.compareTo(BigDecimal.valueOf(1000)) < 0) score += 0.5;

            // Volatility check (avoid extremely volatile assets)
            if (Math.abs(priceChange24h.doubleValue()) < 20) score += 0.5;

            Map<String, Object> result = new HashMap<>();
            result.put("symbol", symbol);
            result.put("score", score);
            result.put("currentPrice", currentPrice);
            result.put("priceChange24h", priceChange24h);
            result.put("reason", generateRecommendationReason(score, priceChange24h));

            return score > 0 ? result : null;

        } catch (Exception e) {
            logger.error("Error analyzing {} for buying: {}", symbol, e.getMessage());
            return null;
        }
    }

    private String generateRecommendationReason(double score, BigDecimal priceChange24h) {
        if (score >= 2.0) return "Strong momentum and favorable price";
        if (score >= 1.0) return "Good momentum";
        if (score > 0) return "Moderate potential";
        return "Limited appeal";
    }

    public Map<String, Object> calculateRiskScore() {
        List<Portfolio> portfolio = tradingService.getPortfolio();
        Map<String, Object> riskAnalysis = new HashMap<>();

        if (portfolio.isEmpty()) {
            riskAnalysis.put("riskScore", 0.0);
            riskAnalysis.put("riskLevel", "NONE");
            riskAnalysis.put("recommendations", Arrays.asList("Add some cryptocurrencies to your portfolio"));
            return riskAnalysis;
        }

        BigDecimal totalValue = tradingService.getTotalPortfolioValue();
        double riskScore = 0.0;
        int highVolatilityCount = 0;

        for (Portfolio p : portfolio) {
            BigDecimal weight = p.getCurrentValue().divide(totalValue, 4, RoundingMode.HALF_UP);
            BigDecimal volatility24h = cryptoPriceService.getPriceChangePercent24h(p.getSymbol()).abs();

            // Higher weight and higher volatility increase risk
            riskScore += weight.doubleValue() * (volatility24h.doubleValue() / 10.0);

            if (volatility24h.compareTo(BigDecimal.valueOf(10)) > 0) {
                highVolatilityCount++;
            }
        }

        // Diversity factor (more assets = lower risk)
        double diversityFactor = Math.max(0, (5 - portfolio.size()) * 0.1);
        riskScore += diversityFactor;

        // Concentration risk (if one asset > 50% of portfolio)
        for (Portfolio p : portfolio) {
            BigDecimal weight = p.getCurrentValue().divide(totalValue, 4, RoundingMode.HALF_UP);
            if (weight.compareTo(BigDecimal.valueOf(0.5)) > 0) {
                riskScore += 1.0;
            }
        }

        String riskLevel;
        List<String> recommendations = new ArrayList<>();

        if (riskScore < 2.0) {
            riskLevel = "LOW";
            recommendations.add("Your portfolio has low risk. Consider adding some growth assets.");
        } else if (riskScore < 4.0) {
            riskLevel = "MODERATE";
            recommendations.add("Your portfolio has moderate risk. Monitor volatility closely.");
        } else if (riskScore < 6.0) {
            riskLevel = "HIGH";
            recommendations.add("Your portfolio has high risk. Consider diversifying or reducing exposure to volatile assets.");
        } else {
            riskLevel = "VERY HIGH";
            recommendations.add("Your portfolio has very high risk. Strongly consider rebalancing to reduce volatility.");
        }

        if (portfolio.size() < 3) {
            recommendations.add("Consider diversifying across more cryptocurrencies.");
        }

        if (highVolatilityCount > portfolio.size() / 2) {
            recommendations.add("Many of your holdings are highly volatile. Consider adding more stable assets.");
        }

        riskAnalysis.put("riskScore", Math.round(riskScore * 100.0) / 100.0);
        riskAnalysis.put("riskLevel", riskLevel);
        riskAnalysis.put("recommendations", recommendations);
        riskAnalysis.put("portfolioSize", portfolio.size());
        riskAnalysis.put("highVolatilityCount", highVolatilityCount);

        return riskAnalysis;
    }

    public Map<String, Object> getTradingSignals() {
        Map<String, Object> signals = new HashMap<>();
        List<String> buySignals = new ArrayList<>();
        List<String> sellSignals = new ArrayList<>();

        List<Portfolio> portfolio = tradingService.getPortfolio();

        for (Portfolio p : portfolio) {
            BigDecimal priceChange24h = cryptoPriceService.getPriceChangePercent24h(p.getSymbol());

            // Simple sell signal: if up more than 15% in 24h, consider taking profits
            if (priceChange24h.compareTo(BigDecimal.valueOf(15)) > 0) {
                sellSignals.add(p.getSymbol() + " (up " + priceChange24h + "% - consider profit taking)");
            }

            // Simple buy signal: if down more than 10% in 24h, might be a dip
            if (priceChange24h.compareTo(BigDecimal.valueOf(-10)) < 0) {
                buySignals.add(p.getSymbol() + " (down " + priceChange24h + "% - potential dip)");
            }
        }

        signals.put("buySignals", buySignals);
        signals.put("sellSignals", sellSignals);
        signals.put("timestamp", new Date());

        return signals;
    }

    public Map<String, Object> getMarketSentiment() {
        Map<String, Object> sentiment = new HashMap<>();

        var allCryptos = cryptoPriceService.getAllCryptos();
        int positiveCount = 0;
        int negativeCount = 0;
        BigDecimal totalChange = BigDecimal.ZERO;

        for (var crypto : allCryptos) {
            BigDecimal change = cryptoPriceService.getPriceChangePercent24h(crypto.getSymbol());
            totalChange = totalChange.add(change);

            if (change.compareTo(BigDecimal.ZERO) > 0) positiveCount++;
            else if (change.compareTo(BigDecimal.ZERO) < 0) negativeCount++;
        }

        BigDecimal avgChange = totalChange.divide(BigDecimal.valueOf(allCryptos.size()), 2, RoundingMode.HALF_UP);

        String marketSentiment;
        if (avgChange.compareTo(BigDecimal.valueOf(2)) > 0) marketSentiment = "BULLISH";
        else if (avgChange.compareTo(BigDecimal.valueOf(-2)) < 0) marketSentiment = "BEARISH";
        else marketSentiment = "NEUTRAL";

        sentiment.put("marketSentiment", marketSentiment);
        sentiment.put("averageChange", avgChange);
        sentiment.put("positiveCount", positiveCount);
        sentiment.put("negativeCount", negativeCount);
        sentiment.put("totalAssets", allCryptos.size());

        return sentiment;
    }
}