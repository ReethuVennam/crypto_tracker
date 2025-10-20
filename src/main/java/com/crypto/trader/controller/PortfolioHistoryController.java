package com.crypto.trader.controller;

import com.crypto.trader.entity.PortfolioSnapshot;
import com.crypto.trader.service.PortfolioSnapshotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/portfolio-history")
@CrossOrigin(origins = "*")
public class PortfolioHistoryController {

    @Autowired
    private PortfolioSnapshotService portfolioSnapshotService;

    @GetMapping("/snapshots")
    public ResponseEntity<List<PortfolioSnapshot>> getAllSnapshots() {
        List<PortfolioSnapshot> snapshots = portfolioSnapshotService.getPortfolioHistory();
        return ResponseEntity.ok(snapshots);
    }

    @GetMapping("/snapshots/recent/{days}")
    public ResponseEntity<List<PortfolioSnapshot>> getRecentSnapshots(@PathVariable int days) {
        List<PortfolioSnapshot> snapshots = portfolioSnapshotService.getPortfolioHistorySinceDays(days);
        return ResponseEntity.ok(snapshots);
    }

    @PostMapping("/snapshots/create")
    public ResponseEntity<?> createManualSnapshot() {
        portfolioSnapshotService.createManualSnapshot();
        return ResponseEntity.ok(Map.of("success", true, "message", "Snapshot created successfully"));
    }
}