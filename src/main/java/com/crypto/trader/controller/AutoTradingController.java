package com.crypto.trader.controller;

import com.crypto.trader.service.AutoTradingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/auto-trading")
@CrossOrigin(origins = "*")
public class AutoTradingController {

    @Autowired
    private AutoTradingService autoTradingService;

    @PostMapping("/buy-threshold")
    public ResponseEntity<?> setAutoBuyThreshold(@RequestBody Map<String, Object> request) {
        try {
            BigDecimal threshold = new BigDecimal(request.get("threshold").toString());
            autoTradingService.setAutoBuyThreshold(threshold);
            return ResponseEntity.ok(Map.of("success", true, "message", "Auto-buy threshold updated"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/buy-amount")
    public ResponseEntity<?> setAutoBuyAmount(@RequestBody Map<String, Object> request) {
        try {
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            autoTradingService.setAutoBuyAmount(amount);
            return ResponseEntity.ok(Map.of("success", true, "message", "Auto-buy amount updated"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/buy/enable")
    public ResponseEntity<?> enableAutoBuy(@RequestBody Map<String, Boolean> request) {
        boolean enabled = request.get("enabled");
        autoTradingService.enableAutoBuy(enabled);
        return ResponseEntity.ok(Map.of("success", true, "message", "Auto-buy " + (enabled ? "enabled" : "disabled")));
    }

    @PostMapping("/rebalance/enable")
    public ResponseEntity<?> enableAutoRebalance(@RequestBody Map<String, Boolean> request) {
        boolean enabled = request.get("enabled");
        autoTradingService.enableAutoRebalance(enabled);
        return ResponseEntity.ok(Map.of("success", true, "message", "Auto-rebalance " + (enabled ? "enabled" : "disabled")));
    }

    @GetMapping("/settings")
    public ResponseEntity<Map<String, Object>> getAutoTradingSettings() {
        return ResponseEntity.ok(Map.of(
            "autoBuyEnabled", autoTradingService.isAutoBuyEnabled(),
            "autoRebalanceEnabled", autoTradingService.isAutoRebalanceEnabled(),
            "autoBuyThreshold", autoTradingService.getAutoBuyThreshold(),
            "autoBuyAmount", autoTradingService.getAutoBuyAmount()
        ));
    }
}