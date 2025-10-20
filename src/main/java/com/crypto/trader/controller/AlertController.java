package com.crypto.trader.controller;

import com.crypto.trader.entity.PriceAlert;
import com.crypto.trader.service.AlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alerts")
@CrossOrigin(origins = "*")
public class AlertController {

    @Autowired
    private AlertService alertService;

    @PostMapping("/create")
    public ResponseEntity<?> createAlert(@RequestBody Map<String, Object> request) {
        try {
            String symbol = (String) request.get("symbol");
            String alertType = (String) request.get("alertType");
            BigDecimal targetPrice = new BigDecimal(request.get("targetPrice").toString());

            alertService.createPriceAlert(symbol, alertType, targetPrice);
            return ResponseEntity.ok(Map.of("success", true, "message", "Alert created successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/active")
    public ResponseEntity<List<PriceAlert>> getActiveAlerts() {
        List<PriceAlert> alerts = alertService.getActiveAlerts();
        return ResponseEntity.ok(alerts);
    }

    @DeleteMapping("/{alertId}")
    public ResponseEntity<?> deleteAlert(@PathVariable Long alertId) {
        try {
            alertService.deleteAlert(alertId);
            return ResponseEntity.ok(Map.of("success", true, "message", "Alert deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}