package com.crypto.trader.controller;

import com.crypto.trader.service.ExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/export")
@CrossOrigin(origins = "*")
public class ExportController {

    @Autowired
    private ExportService exportService;

    @GetMapping("/portfolio/csv")
    public ResponseEntity<byte[]> exportPortfolioToCSV() {
        String filename = exportService.exportPortfolioToCSV();
        if (filename == null) {
            return ResponseEntity.badRequest().build();
        }

        // In a real implementation, you'd read the file and return its bytes
        // For demo purposes, returning a simple response
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.TEXT_PLAIN)
                .body(("Portfolio exported to: " + filename).getBytes());
    }

    @GetMapping("/transactions/csv")
    public ResponseEntity<byte[]> exportTransactionsToCSV() {
        String filename = exportService.exportTransactionsToCSV();
        if (filename == null) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.TEXT_PLAIN)
                .body(("Transactions exported to: " + filename).getBytes());
    }

    @GetMapping("/portfolio/json")
    public ResponseEntity<byte[]> exportPortfolioToJSON() {
        String filename = exportService.exportPortfolioToJSON();
        if (filename == null) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.APPLICATION_JSON)
                .body(("Portfolio exported to: " + filename).getBytes());
    }

    @GetMapping("/performance-report")
    public ResponseEntity<byte[]> exportPerformanceReport() {
        String filename = exportService.exportPerformanceReport();
        if (filename == null) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.TEXT_PLAIN)
                .body(("Performance report exported to: " + filename).getBytes());
    }
}