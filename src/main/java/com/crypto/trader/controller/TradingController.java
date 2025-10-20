package com.crypto.trader.controller;

import com.crypto.trader.entity.Portfolio;
import com.crypto.trader.entity.Transaction;
import com.crypto.trader.service.TradingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/trading")
@CrossOrigin(origins = "*")
public class TradingController {

    @Autowired
    private TradingService tradingService;

    @PostMapping("/buy")
    public ResponseEntity<?> buyCrypto(@RequestBody Map<String, Object> request) {
        try {
            String symbol = (String) request.get("symbol");
            BigDecimal quantity = new BigDecimal(request.get("quantity").toString());

            boolean success = tradingService.buyCrypto(symbol, quantity);
            if (success) {
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Successfully bought " + quantity + " " + symbol
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Failed to buy crypto"
                ));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/sell")
    public ResponseEntity<?> sellCrypto(@RequestBody Map<String, Object> request) {
        try {
            String symbol = (String) request.get("symbol");
            BigDecimal quantity = new BigDecimal(request.get("quantity").toString());

            boolean success = tradingService.sellCrypto(symbol, quantity);
            if (success) {
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Successfully sold " + quantity + " " + symbol
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Failed to sell crypto"
                ));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/portfolio")
    public ResponseEntity<List<Portfolio>> getPortfolio() {
        List<Portfolio> portfolio = tradingService.getPortfolio();
        return ResponseEntity.ok(portfolio);
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<Transaction>> getTransactionHistory() {
        List<Transaction> transactions = tradingService.getTransactionHistory();
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/portfolio-value")
    public ResponseEntity<BigDecimal> getTotalPortfolioValue() {
        BigDecimal value = tradingService.getTotalPortfolioValue();
        return ResponseEntity.ok(value);
    }
}