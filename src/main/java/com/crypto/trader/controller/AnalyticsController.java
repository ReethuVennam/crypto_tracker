package com.crypto.trader.controller;

import com.crypto.trader.service.PortfolioAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {

    @Autowired
    private PortfolioAnalyticsService portfolioAnalyticsService;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getPortfolioDashboard() {
        Map<String, Object> dashboard = portfolioAnalyticsService.getPortfolioDashboard();
        return ResponseEntity.ok(dashboard);
    }

    @GetMapping("/pnl")
    public ResponseEntity<Map<String, ?>> getRealTimePnL() {
        Map<String, ?> pnl = portfolioAnalyticsService.getRealTimePnL();
        return ResponseEntity.ok(pnl);
    }

    @GetMapping("/portfolio-value")
    public ResponseEntity<Double> getTotalPortfolioValue() {
        double value = portfolioAnalyticsService.getTotalPortfolioValue().doubleValue();
        return ResponseEntity.ok(value);
    }

    @GetMapping("/portfolio-pnl")
    public ResponseEntity<Double> getTotalPortfolioPnL() {
        double pnl = portfolioAnalyticsService.getTotalPortfolioPnL().doubleValue();
        return ResponseEntity.ok(pnl);
    }

    @GetMapping("/portfolio-pnl-percent")
    public ResponseEntity<Double> getTotalPortfolioPnLPercent() {
        double pnlPercent = portfolioAnalyticsService.getTotalPortfolioPnLPercent().doubleValue();
        return ResponseEntity.ok(pnlPercent);
    }

    @GetMapping("/best-performers")
    public ResponseEntity<?> getBestPerformers24h() {
        var performers = portfolioAnalyticsService.getBestPerformers24h();
        return ResponseEntity.ok(performers);
    }

    @GetMapping("/worst-performers")
    public ResponseEntity<?> getWorstPerformers24h() {
        var performers = portfolioAnalyticsService.getWorstPerformers24h();
        return ResponseEntity.ok(performers);
    }

    @GetMapping("/trend-graph/{symbol}/{days}")
    public ResponseEntity<String> getTrendGraph(@PathVariable String symbol, @PathVariable int days) {
        String graph = portfolioAnalyticsService.generateTrendGraph(symbol, days);
        return ResponseEntity.ok(graph);
    }
}