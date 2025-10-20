package com.crypto.trader.controller;

import com.crypto.trader.entity.CryptoMaster;
import com.crypto.trader.service.CryptoPriceService;
import com.crypto.trader.service.EnhancedCryptoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/crypto")
@CrossOrigin(origins = "*")
public class CryptoController {

    @Autowired
    private CryptoPriceService cryptoPriceService;

    @Autowired
    private EnhancedCryptoService enhancedCryptoService;

    @GetMapping("/all")
    public ResponseEntity<List<CryptoMaster>> getAllCryptos() {
        List<CryptoMaster> cryptos = cryptoPriceService.getAllCryptos();
        return ResponseEntity.ok(cryptos);
    }

    @GetMapping("/price/{symbol}")
    public ResponseEntity<BigDecimal> getCurrentPrice(@PathVariable String symbol) {
        BigDecimal price = cryptoPriceService.getCurrentPrice(symbol);
        return ResponseEntity.ok(price);
    }

    @PostMapping("/refresh-prices")
    public ResponseEntity<?> refreshPrices() {
        try {
            cryptoPriceService.fetchAndUpdatePrices();
            return ResponseEntity.ok(Map.of("success", true, "message", "Prices updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/prices/{currency}")
    public ResponseEntity<Map<String, BigDecimal>> getPricesInCurrency(@PathVariable String currency) {
        Map<String, BigDecimal> prices = enhancedCryptoService.getPricesInCurrency(currency);
        return ResponseEntity.ok(prices);
    }

    @GetMapping("/compare/{symbol}")
    public ResponseEntity<Map<String, Map<String, BigDecimal>>> compareExchangePrices(@PathVariable String symbol) {
        Map<String, Map<String, BigDecimal>> comparison = enhancedCryptoService.compareExchangePrices(symbol);
        return ResponseEntity.ok(comparison);
    }

    @GetMapping("/news")
    public ResponseEntity<List<Map<String, Object>>> getCryptoNews() {
        List<Map<String, Object>> news = enhancedCryptoService.getCryptoNews();
        return ResponseEntity.ok(news);
    }

    @GetMapping("/sentiment/{symbol}")
    public ResponseEntity<Map<String, Object>> getSentimentAnalysis(@PathVariable String symbol) {
        Map<String, Object> sentiment = enhancedCryptoService.getSentimentAnalysis(symbol);
        return ResponseEntity.ok(sentiment);
    }

    @GetMapping("/supported-currencies")
    public ResponseEntity<List<String>> getSupportedCurrencies() {
        List<String> currencies = enhancedCryptoService.getSupportedCurrencies();
        return ResponseEntity.ok(currencies);
    }
}