package com.crypto.trader.controller;

import com.crypto.trader.entity.CryptoMaster;
import com.crypto.trader.service.SearchFilterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
@CrossOrigin(origins = "*")
public class SearchController {

    @Autowired
    private SearchFilterService searchFilterService;

    @GetMapping("/cryptos")
    public ResponseEntity<List<CryptoMaster>> searchCryptos(@RequestParam String query) {
        List<CryptoMaster> results = searchFilterService.searchCryptos(query);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/filter/price")
    public ResponseEntity<List<CryptoMaster>> filterByPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice) {
        List<CryptoMaster> results = searchFilterService.filterByPriceRange(minPrice, maxPrice);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/sort")
    public ResponseEntity<List<CryptoMaster>> sortCryptos(
            @RequestParam String sortBy,
            @RequestParam String sortDir) {
        List<CryptoMaster> results = searchFilterService.sortCryptos(sortBy, sortDir);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/watchlist")
    public ResponseEntity<List<CryptoMaster>> getWatchlist() {
        List<CryptoMaster> watchlist = searchFilterService.getWatchlistCryptos();
        return ResponseEntity.ok(watchlist);
    }

    @PostMapping("/watchlist/add")
    public ResponseEntity<?> addToWatchlist(@RequestBody Map<String, String> request) {
        String symbol = request.get("symbol");
        boolean success = searchFilterService.addToWatchlist(symbol);
        if (success) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Added to watchlist"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Failed to add to watchlist"));
        }
    }

    @DeleteMapping("/watchlist/remove/{symbol}")
    public ResponseEntity<?> removeFromWatchlist(@PathVariable String symbol) {
        boolean success = searchFilterService.removeFromWatchlist(symbol);
        if (success) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Removed from watchlist"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Failed to remove from watchlist"));
        }
    }

    @GetMapping("/top-gainers")
    public ResponseEntity<List<CryptoMaster>> getTopGainers(@RequestParam(defaultValue = "5") int limit) {
        List<CryptoMaster> gainers = searchFilterService.getTopGainers(limit);
        return ResponseEntity.ok(gainers);
    }

    @GetMapping("/top-losers")
    public ResponseEntity<List<CryptoMaster>> getTopLosers(@RequestParam(defaultValue = "5") int limit) {
        List<CryptoMaster> losers = searchFilterService.getTopLosers(limit);
        return ResponseEntity.ok(losers);
    }
}