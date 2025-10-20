package com.crypto.trader.controller;

import com.crypto.trader.service.TradingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
@CrossOrigin(origins = "*")
public class WalletController {

    @Autowired
    private TradingService tradingService;

    @GetMapping("/balance")
    public ResponseEntity<BigDecimal> getWalletBalance() {
        BigDecimal balance = tradingService.getWalletBalance();
        return ResponseEntity.ok(balance);
    }

    @PostMapping("/deposit")
    public ResponseEntity<?> depositFunds(@RequestBody Map<String, Object> request) {
        try {
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            boolean success = tradingService.depositToWallet(amount);
            if (success) {
                return ResponseEntity.ok(Map.of("success", true, "message", "Deposit successful"));
            } else {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Deposit failed"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/withdraw")
    public ResponseEntity<?> withdrawFunds(@RequestBody Map<String, Object> request) {
        try {
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            boolean success = tradingService.withdrawFromWallet(amount);
            if (success) {
                return ResponseEntity.ok(Map.of("success", true, "message", "Withdrawal successful"));
            } else {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Insufficient balance"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}