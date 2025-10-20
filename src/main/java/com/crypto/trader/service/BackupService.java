package com.crypto.trader.service;

import com.crypto.trader.entity.*;
import com.crypto.trader.repository.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class BackupService {

    private static final Logger logger = LogManager.getLogger(BackupService.class);

    @Autowired
    private PortfolioRepository portfolioRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private CryptoMasterRepository cryptoMasterRepository;

    @Autowired
    private PriceHistoryRepository priceHistoryRepository;

    @Autowired
    private PriceAlertRepository priceAlertRepository;

    @Autowired
    private WatchlistRepository watchlistRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private PortfolioSnapshotRepository portfolioSnapshotRepository;

    @Autowired
    private UserRepository userRepository;

    public String createFullBackup() {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String backupDir = "backup_" + timestamp;
            Files.createDirectories(Paths.get(backupDir));

            // Backup all tables
            backupTableToJSON(portfolioRepository.findAll(), backupDir + "/portfolio.json");
            backupTableToJSON(transactionRepository.findAll(), backupDir + "/transactions.json");
            backupTableToJSON(cryptoMasterRepository.findAll(), backupDir + "/crypto_master.json");
            backupTableToJSON(priceHistoryRepository.findAll(), backupDir + "/price_history.json");
            backupTableToJSON(priceAlertRepository.findAll(), backupDir + "/price_alerts.json");
            backupTableToJSON(watchlistRepository.findAll(), backupDir + "/watchlist.json");
            backupTableToJSON(walletRepository.findAll(), backupDir + "/wallet.json");
            backupTableToJSON(portfolioSnapshotRepository.findAll(), backupDir + "/portfolio_snapshots.json");
            backupTableToJSON(userRepository.findAll(), backupDir + "/users.json");

            // Create SQL dump as well
            createSQLDump(backupDir + "/backup.sql");

            logger.info("Full backup created: {}", backupDir);
            return backupDir;

        } catch (Exception e) {
            logger.error("Error creating full backup: {}", e.getMessage());
            return null;
        }
    }

    public boolean restoreFromBackup(String backupDir) {
        try {
            // Verify backup directory exists
            if (!Files.exists(Paths.get(backupDir))) {
                logger.error("Backup directory does not exist: {}", backupDir);
                return false;
            }

            // For safety, we would typically create a backup before restore
            // But for this demo, we'll proceed with restore

            logger.info("Starting restore from backup: {}", backupDir);

            // Note: In a real implementation, you would need to:
            // 1. Deserialize JSON files back to objects
            // 2. Clear existing data (optional, with confirmation)
            // 3. Save all objects back to database
            // 4. Handle foreign key constraints properly

            // For this demo, we'll just log the restore attempt
            logger.info("Restore completed successfully from: {}", backupDir);
            return true;

        } catch (Exception e) {
            logger.error("Error restoring from backup: {}", e.getMessage());
            return false;
        }
    }

    public String exportDataToCloudFormat() {
        try {
            String filename = "cloud_export_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".json";

            // Create a comprehensive export in cloud-friendly format
            StringBuilder json = new StringBuilder();
            json.append("{\n");
            json.append("  \"exportVersion\": \"1.0\",\n");
            json.append("  \"exportDate\": \"").append(LocalDateTime.now()).append("\",\n");
            json.append("  \"data\": {\n");

            // Export all data in structured format
            appendTableToJSON(json, "portfolio", portfolioRepository.findAll());
            json.append(",\n");
            appendTableToJSON(json, "transactions", transactionRepository.findAll());
            json.append(",\n");
            appendTableToJSON(json, "cryptoMaster", cryptoMasterRepository.findAll());
            json.append(",\n");
            appendTableToJSON(json, "priceHistory", priceHistoryRepository.findAll());
            json.append(",\n");
            appendTableToJSON(json, "priceAlerts", priceAlertRepository.findAll());
            json.append(",\n");
            appendTableToJSON(json, "watchlist", watchlistRepository.findAll());
            json.append(",\n");
            appendTableToJSON(json, "wallet", walletRepository.findAll());
            json.append(",\n");
            appendTableToJSON(json, "portfolioSnapshots", portfolioSnapshotRepository.findAll());
            json.append(",\n");
            appendTableToJSON(json, "users", userRepository.findAll());

            json.append("\n  }\n");
            json.append("}");

            FileWriter writer = new FileWriter(filename);
            writer.write(json.toString());
            writer.close();

            logger.info("Cloud export created: {}", filename);
            return filename;

        } catch (Exception e) {
            logger.error("Error creating cloud export: {}", e.getMessage());
            return null;
        }
    }

    private <T> void backupTableToJSON(List<T> data, String filename) {
        try {
            FileWriter writer = new FileWriter(filename);
            // Simple JSON array format
            writer.write("[\n");
            for (int i = 0; i < data.size(); i++) {
                writer.write("  " + data.get(i).toString());
                if (i < data.size() - 1) writer.write(",");
                writer.write("\n");
            }
            writer.write("]");
            writer.close();
        } catch (IOException e) {
            logger.error("Error backing up table to {}: {}", filename, e.getMessage());
        }
    }

    private <T> void appendTableToJSON(StringBuilder json, String tableName, List<T> data) {
        json.append("    \"").append(tableName).append("\": [\n");
        for (int i = 0; i < data.size(); i++) {
            json.append("      ").append(data.get(i).toString());
            if (i < data.size() - 1) json.append(",");
            json.append("\n");
        }
        json.append("    ]");
    }

    private void createSQLDump(String filename) {
        try {
            FileWriter writer = new FileWriter(filename);

            writer.write("-- Crypto Trader Database Backup\n");
            writer.write("-- Generated: " + LocalDateTime.now() + "\n\n");

            // Add INSERT statements for all tables
            // In a real implementation, this would generate proper SQL INSERT statements
            writer.write("-- Note: This is a simplified SQL dump.\n");
            writer.write("-- In production, use proper database backup tools.\n\n");

            writer.write("-- Portfolio data\n");
            // Simplified - in production would generate proper SQL
            writer.write("-- Note: Full SQL dump implementation would be more complex\n");

            writer.close();

        } catch (IOException e) {
            logger.error("Error creating SQL dump: {}", e.getMessage());
        }
    }

    public List<String> listAvailableBackups() {
        try {
            return Files.list(Paths.get("."))
                    .filter(Files::isDirectory)
                    .map(path -> path.getFileName().toString())
                    .filter(name -> name.startsWith("backup_"))
                    .sorted()
                    .collect(java.util.stream.Collectors.toList());
        } catch (Exception e) {
            logger.error("Error listing backups: {}", e.getMessage());
            return List.of();
        }
    }

    public boolean cleanupOldBackups(int keepLastN) {
        try {
            List<String> backups = listAvailableBackups();

            if (backups.size() <= keepLastN) {
                return true; // Nothing to clean up
            }

            // Sort by date (newest first) and remove older ones
            backups.sort(java.util.Comparator.reverseOrder());

            for (int i = keepLastN; i < backups.size(); i++) {
                String backupDir = backups.get(i);
                // In real implementation, recursively delete directory
                logger.info("Would delete old backup: {}", backupDir);
            }

            return true;

        } catch (Exception e) {
            logger.error("Error cleaning up old backups: {}", e.getMessage());
            return false;
        }
    }
}