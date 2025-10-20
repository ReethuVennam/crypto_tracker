package com.crypto.trader.controller;

import com.crypto.trader.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AIController {

    @Autowired
    private AIService aiService;

    @GetMapping("/recommendations")
    public ResponseEntity<List<Map<String, Object>>> getBuyRecommendations() {
        List<Map<String, Object>> recommendations = aiService.getBuyRecommendations();
        return ResponseEntity.ok(recommendations);
    }

    @GetMapping("/risk-assessment")
    public ResponseEntity<Map<String, Object>> getRiskAssessment() {
        Map<String, Object> riskAnalysis = aiService.calculateRiskScore();
        return ResponseEntity.ok(riskAnalysis);
    }

    @GetMapping("/trading-signals")
    public ResponseEntity<Map<String, Object>> getTradingSignals() {
        Map<String, Object> signals = aiService.getTradingSignals();
        return ResponseEntity.ok(signals);
    }

    @GetMapping("/market-sentiment")
    public ResponseEntity<Map<String, Object>> getMarketSentiment() {
        Map<String, Object> sentiment = aiService.getMarketSentiment();
        return ResponseEntity.ok(sentiment);
    }

    @GetMapping("/sentiment/{symbol}")
    public ResponseEntity<Map<String, Object>> getAssetSentiment(@PathVariable String symbol) {
        Map<String, Object> sentiment = aiService.getSentimentAnalysis(symbol);
        return ResponseEntity.ok(sentiment);
    }
}