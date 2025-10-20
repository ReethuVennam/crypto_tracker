package com.crypto.trader.controller;

import com.crypto.trader.service.BackupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/backup")
@CrossOrigin(origins = "*")
public class BackupController {

    @Autowired
    private BackupService backupService;

    @PostMapping("/create")
    public ResponseEntity<?> createBackup() {
        String backupDir = backupService.createFullBackup();
        if (backupDir != null) {
            return ResponseEntity.ok(Map.of("success", true, "backupPath", backupDir));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Backup failed"));
        }
    }

    @GetMapping("/list")
    public ResponseEntity<List<String>> listBackups() {
        List<String> backups = backupService.listAvailableBackups();
        return ResponseEntity.ok(backups);
    }

    @PostMapping("/restore")
    public ResponseEntity<?> restoreBackup(@RequestBody Map<String, String> request) {
        String backupPath = request.get("backupPath");
        boolean success = backupService.restoreFromBackup(backupPath);
        if (success) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Restore completed"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Restore failed"));
        }
    }

    @PostMapping("/cleanup")
    public ResponseEntity<?> cleanupBackups(@RequestBody Map<String, Integer> request) {
        int keepLastN = request.get("keepLastN");
        boolean success = backupService.cleanupOldBackups(keepLastN);
        if (success) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Cleanup completed"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Cleanup failed"));
        }
    }

    @GetMapping("/export-cloud")
    public ResponseEntity<?> exportForCloud() {
        String exportPath = backupService.exportDataToCloudFormat();
        if (exportPath != null) {
            return ResponseEntity.ok(Map.of("success", true, "exportPath", exportPath));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Export failed"));
        }
    }
}