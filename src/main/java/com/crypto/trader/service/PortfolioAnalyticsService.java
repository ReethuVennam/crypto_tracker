package com.crypto.trader.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.AbstractMap;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.crypto.trader.entity.Portfolio;
import com.crypto.trader.entity.PriceHistory;

@Service
public class PortfolioAnalyticsService {

    @Autowired
    private TradingService tradingService;

    @Autowired
    private CryptoPriceService cryptoPriceService;

    public Map<String, BigDecimal> getRealTimePnL() {
        List<Portfolio> portfolios = tradingService.getPortfolio();
        Map<String, BigDecimal> pnlMap = new HashMap<>();

        for (Portfolio p : portfolios) {
            BigDecimal unrealizedPnL = p.getUnrealizedProfitLoss();
            pnlMap.put(p.getSymbol(), unrealizedPnL);
        }

        return pnlMap;
    }

    public BigDecimal getTotalPortfolioValue() {
        return tradingService.getTotalPortfolioValue();
    }

    public BigDecimal getTotalPortfolioPnL() {
        List<Portfolio> portfolios = tradingService.getPortfolio();
        return portfolios.stream()
                .map(Portfolio::getUnrealizedProfitLoss)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalPortfolioPnLPercent() {
        BigDecimal totalValue = getTotalPortfolioValue();
        BigDecimal totalPnL = getTotalPortfolioPnL();
        if (totalValue.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;

        BigDecimal costBasis = totalValue.subtract(totalPnL);
        if (costBasis.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;

        return totalPnL.divide(costBasis, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
    }

    public List<Map.Entry<String, BigDecimal>> getBestPerformers24h() {
        List<Portfolio> portfolios = tradingService.getPortfolio();
        return portfolios.stream()
                .map(p -> {
                    BigDecimal changePercent = cryptoPriceService.getPriceChangePercent24h(p.getSymbol());
                    return new AbstractMap.SimpleEntry<>(p.getSymbol(), changePercent);
                })
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .collect(Collectors.toList());
    }

    public List<Map.Entry<String, BigDecimal>> getWorstPerformers24h() {
        List<Portfolio> portfolios = tradingService.getPortfolio();
        return portfolios.stream()
                .map(p -> {
                    BigDecimal changePercent = cryptoPriceService.getPriceChangePercent24h(p.getSymbol());
                    return new AbstractMap.SimpleEntry<>(p.getSymbol(), changePercent);
                })
                .sorted(Map.Entry.comparingByValue())
                .collect(Collectors.toList());
    }

    public String generateTrendGraph(String symbol, int days) {
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        List<PriceHistory> history = cryptoPriceService.getPriceHistorySince(symbol, since);

        if (history.isEmpty()) return "No price history available for " + symbol;

        // Sort by timestamp ascending
        history.sort(Comparator.comparing(PriceHistory::getTimestamp));

        // Find min and max prices for scaling
        BigDecimal minPrice = history.stream().map(PriceHistory::getPrice).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal maxPrice = history.stream().map(PriceHistory::getPrice).max(BigDecimal::compareTo).orElse(BigDecimal.ONE);

        StringBuilder graph = new StringBuilder();
        graph.append("Price Trend for ").append(symbol.toUpperCase()).append(" (Last ").append(days).append(" days)\n");
        graph.append("Price range: $").append(minPrice).append(" - $").append(maxPrice).append("\n\n");

        int graphWidth = 50;
        for (PriceHistory ph : history) {
            BigDecimal normalizedPrice = ph.getPrice().subtract(minPrice);
            BigDecimal range = maxPrice.subtract(minPrice);
            int position = range.compareTo(BigDecimal.ZERO) == 0 ? 0 :
                normalizedPrice.divide(range, 2, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(graphWidth)).intValue();

            String bar = "*".repeat(Math.max(1, position + 1));
            graph.append(String.format("%-10s | %s $%.2f\n",
                ph.getTimestamp().toLocalDate().toString(),
                bar,
                ph.getPrice()));
        }

        return graph.toString();
    }

    public Map<String, Object> getPortfolioDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalValue", getTotalPortfolioValue());
        dashboard.put("totalPnL", getTotalPortfolioPnL());
        dashboard.put("totalPnLPercent", getTotalPortfolioPnLPercent());
        dashboard.put("realTimePnL", getRealTimePnL());
        dashboard.put("bestPerformers24h", getBestPerformers24h().subList(0, Math.min(3, getBestPerformers24h().size())));
        dashboard.put("worstPerformers24h", getWorstPerformers24h().subList(0, Math.min(3, getWorstPerformers24h().size())));
        return dashboard;
    }
}