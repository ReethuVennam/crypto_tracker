package com.crypto.trader.service;

import com.crypto.trader.entity.Portfolio;
import com.crypto.trader.entity.Transaction;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExportService {

    private static final Logger logger = LogManager.getLogger(ExportService.class);

    @Autowired
    private TradingService tradingService;

    @Autowired
    private PortfolioAnalyticsService portfolioAnalyticsService;

    public String exportPortfolioToCSV() {
        try {
            String filename = "portfolio_export_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";
            FileWriter writer = new FileWriter(filename);

            // Write header
            writer.write("Symbol,Quantity,Avg Buy Price,Current Price,Current Value,Unrealized P&L\n");

            // Write data
            List<Portfolio> portfolio = tradingService.getPortfolio();
            for (Portfolio p : portfolio) {
                BigDecimal currentPrice = p.getCurrentValue().divide(p.getQuantity(), 2, BigDecimal.ROUND_HALF_UP);
                BigDecimal unrealizedPnL = p.getUnrealizedProfitLoss();

                writer.write(String.format("%s,%.8f,%.2f,%.2f,%.2f,%.2f\n",
                    p.getSymbol(), p.getQuantity(), p.getAvgBuyPrice(),
                    currentPrice, p.getCurrentValue(), unrealizedPnL));
            }

            writer.close();
            logger.info("Portfolio exported to CSV: {}", filename);
            return filename;

        } catch (IOException e) {
            logger.error("Error exporting portfolio to CSV: {}", e.getMessage());
            return null;
        }
    }

    public String exportTransactionsToCSV() {
        try {
            String filename = "transactions_export_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";
            FileWriter writer = new FileWriter(filename);

            // Write header
            writer.write("ID,Symbol,Type,Quantity,Price,Total Value,Timestamp\n");

            // Write data
            List<Transaction> transactions = tradingService.getTransactionHistory();
            for (Transaction t : transactions) {
                writer.write(String.format("%d,%s,%s,%.8f,%.2f,%.2f,%s\n",
                    t.getId(), t.getSymbol(), t.getType(), t.getQuantity(),
                    t.getPrice(), t.getTotalValue(), t.getTimestamp()));
            }

            writer.close();
            logger.info("Transactions exported to CSV: {}", filename);
            return filename;

        } catch (IOException e) {
            logger.error("Error exporting transactions to CSV: {}", e.getMessage());
            return null;
        }
    }

    public String exportPortfolioToJSON() {
        try {
            String filename = "portfolio_export_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".json";
            FileWriter writer = new FileWriter(filename);

            var dashboard = portfolioAnalyticsService.getPortfolioDashboard();

            StringBuilder json = new StringBuilder();
            json.append("{\n");
            json.append("  \"exportDate\": \"").append(LocalDateTime.now()).append("\",\n");
            json.append("  \"totalValue\": ").append(dashboard.get("totalValue")).append(",\n");
            json.append("  \"totalPnL\": ").append(dashboard.get("totalPnL")).append(",\n");
            json.append("  \"totalPnLPercent\": ").append(dashboard.get("totalPnLPercent")).append(",\n");
            json.append("  \"portfolio\": [\n");

            List<Portfolio> portfolio = tradingService.getPortfolio();
            for (int i = 0; i < portfolio.size(); i++) {
                Portfolio p = portfolio.get(i);
                BigDecimal currentPrice = p.getCurrentValue().divide(p.getQuantity(), 2, BigDecimal.ROUND_HALF_UP);

                json.append("    {\n");
                json.append("      \"symbol\": \"").append(p.getSymbol()).append("\",\n");
                json.append("      \"quantity\": ").append(p.getQuantity()).append(",\n");
                json.append("      \"avgBuyPrice\": ").append(p.getAvgBuyPrice()).append(",\n");
                json.append("      \"currentPrice\": ").append(currentPrice).append(",\n");
                json.append("      \"currentValue\": ").append(p.getCurrentValue()).append(",\n");
                json.append("      \"unrealizedPnL\": ").append(p.getUnrealizedProfitLoss()).append("\n");
                json.append("    }");

                if (i < portfolio.size() - 1) {
                    json.append(",");
                }
                json.append("\n");
            }

            json.append("  ]\n");
            json.append("}");

            writer.write(json.toString());
            writer.close();

            logger.info("Portfolio exported to JSON: {}", filename);
            return filename;

        } catch (IOException e) {
            logger.error("Error exporting portfolio to JSON: {}", e.getMessage());
            return null;
        }
    }

    public String exportPerformanceReport() {
        try {
            String filename = "performance_report_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";
            FileWriter writer = new FileWriter(filename);

            writer.write("CRYPTO TRADER PERFORMANCE REPORT\n");
            writer.write("Generated: " + LocalDateTime.now() + "\n\n");

            var dashboard = portfolioAnalyticsService.getPortfolioDashboard();

            writer.write(String.format("Total Portfolio Value: $%.2f\n", dashboard.get("totalValue")));
            writer.write(String.format("Total Unrealized P&L: $%.2f (%.2f%%)\n\n",
                dashboard.get("totalPnL"), dashboard.get("totalPnLPercent")));

            writer.write("TOP PERFORMERS (24h):\n");
            @SuppressWarnings("unchecked")
            List<java.util.Map.Entry<String, BigDecimal>> bestPerformers =
                (List<java.util.Map.Entry<String, BigDecimal>>) dashboard.get("bestPerformers24h");
            for (var entry : bestPerformers) {
                writer.write(String.format("  %s: %.2f%%\n", entry.getKey(), entry.getValue()));
            }

            writer.write("\nWORST PERFORMERS (24h):\n");
            @SuppressWarnings("unchecked")
            List<java.util.Map.Entry<String, BigDecimal>> worstPerformers =
                (List<java.util.Map.Entry<String, BigDecimal>>) dashboard.get("worstPerformers24h");
            for (var entry : worstPerformers) {
                writer.write(String.format("  %s: %.2f%%\n", entry.getKey(), entry.getValue()));
            }

            writer.write("\nPORTFOLIO DETAILS:\n");
            List<Portfolio> portfolio = tradingService.getPortfolio();
            for (Portfolio p : portfolio) {
                BigDecimal currentPrice = p.getCurrentValue().divide(p.getQuantity(), 2, BigDecimal.ROUND_HALF_UP);
                writer.write(String.format("%s: %.8f units @ $%.2f (Current: $%.2f, Value: $%.2f, P&L: $%.2f)\n",
                    p.getSymbol(), p.getQuantity(), p.getAvgBuyPrice(),
                    currentPrice, p.getCurrentValue(), p.getUnrealizedProfitLoss()));
            }

            writer.close();
            logger.info("Performance report exported: {}", filename);
            return filename;

        } catch (IOException e) {
            logger.error("Error exporting performance report: {}", e.getMessage());
            return null;
        }
    }

    public boolean deleteExportFile(String filename) {
        try {
            Files.deleteIfExists(Paths.get(filename));
            logger.info("Export file deleted: {}", filename);
            return true;
        } catch (IOException e) {
            logger.error("Error deleting export file {}: {}", filename, e.getMessage());
            return false;
        }
    }
}