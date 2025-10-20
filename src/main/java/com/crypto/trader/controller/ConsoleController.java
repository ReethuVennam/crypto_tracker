package com.crypto.trader.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.crypto.trader.entity.Portfolio;
import com.crypto.trader.entity.Transaction;
import com.crypto.trader.service.AlertService;
import com.crypto.trader.service.AutoTradingService;
import com.crypto.trader.service.CryptoPriceService;
import com.crypto.trader.service.EnhancedCryptoService;
import com.crypto.trader.service.InteractiveCommandService;
import com.crypto.trader.service.PortfolioAnalyticsService;
import com.crypto.trader.service.PortfolioSnapshotService;
import com.crypto.trader.service.SearchFilterService;
import com.crypto.trader.service.TradingService;
import com.crypto.trader.service.UserService;
import com.crypto.trader.service.ExportService;
import com.crypto.trader.service.AIService;
import com.crypto.trader.service.BackupService;
import com.crypto.trader.service.GamificationService;

@Component
public class ConsoleController {
    
    private static final Logger logger = LogManager.getLogger(ConsoleController.class);
    
    @Autowired
    private TradingService tradingService;

    @Autowired
    private CryptoPriceService cryptoPriceService;

    @Autowired
    private PortfolioAnalyticsService portfolioAnalyticsService;

    @Autowired
    private AlertService alertService;

    @Autowired
    private AutoTradingService autoTradingService;

    @Autowired
    private EnhancedCryptoService enhancedCryptoService;

    @Autowired
    private SearchFilterService searchFilterService;

    @Autowired
    private InteractiveCommandService interactiveCommandService;

    @Autowired
    private PortfolioSnapshotService portfolioSnapshotService;

    @Autowired
    private UserService userService;

    @Autowired
    private ExportService exportService;

    @Autowired
    private AIService aiService;

    @Autowired
    private BackupService backupService;

    @Autowired
    private GamificationService gamificationService;
    
    private final Scanner scanner = new Scanner(System.in);
    
    public void startConsole() {
        logger.info("Starting Crypto Trader Console Application");
        
        // Fetch initial prices
        System.out.println("Fetching latest crypto prices...");
        cryptoPriceService.fetchAndUpdatePrices();
        
        boolean running = true;
        while (running) {
            displayMenu();
            int choice = getIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1:
                    handleBuyCrypto();
                    break;
                case 2:
                    handleSellCrypto();
                    break;
                case 3:
                    handleViewPortfolio();
                    break;
                case 4:
                    handleViewTransactionHistory();
                    break;
                case 5:
                    handleRefreshPrices();
                    break;
                case 6:
                    handlePortfolioAnalytics();
                    break;
                case 7:
                    handlePriceTrendGraph();
                    break;
                case 8:
                    handlePriceAlerts();
                    break;
                case 9:
                    handleAutoTradingSettings();
                    break;
                case 10:
                    handleMultiCurrencyPrices();
                    break;
                case 11:
                    handleCompareExchanges();
                    break;
                case 12:
                    handleCryptoNews();
                    break;
                case 13:
                    handleSentimentAnalysis();
                    break;
                case 14:
                    handleSearchAndFilter();
                    break;
                case 15:
                    handleInteractiveCommands();
                    break;
                case 16:
                    handleWalletManagement();
                    break;
                case 17:
                    handlePortfolioHistory();
                    break;
                case 18:
                    handleUserAccount();
                    break;
                case 19:
                    handleExportData();
                    break;
                case 20:
                    handleAIInsights();
                    break;
                case 21:
                    handleBackupAndRestore();
                    break;
                case 22:
                    // Placeholder for achievements - method not implemented yet
                    System.out.println("Achievements & Leaderboard feature coming soon!");
                    break;
                case 23:
                    System.out.println("Thank you for using Crypto Trader!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
            
            if (running) {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }
        }
        
        scanner.close();
        logger.info("Crypto Trader Console Application stopped");
    }
    
    private void displayMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("           CRYPTO TRADER CONSOLE");
        System.out.println("=".repeat(50));
        System.out.println("1. Buy Crypto");
        System.out.println("2. Sell Crypto");
        System.out.println("3. View Portfolio");
        System.out.println("4. View Transaction History");
        System.out.println("5. Refresh Live Prices");
        System.out.println("6. Portfolio Analytics Dashboard");
        System.out.println("7. View Price Trend Graph");
        System.out.println("8. Price Alerts");
        System.out.println("9. Auto Trading Settings");
        System.out.println("10. Multi-Currency Prices");
        System.out.println("11. Compare Exchanges");
        System.out.println("12. Crypto News");
        System.out.println("13. Sentiment Analysis");
        System.out.println("14. Search & Filter");
        System.out.println("15. Interactive Commands");
        System.out.println("16. Wallet Management");
        System.out.println("17. Portfolio History");
        System.out.println("18. User Account");
        System.out.println("19. Export Data");
        System.out.println("20. AI Insights");
        System.out.println("21. Backup & Restore");
        System.out.println("22. Achievements & Leaderboard");
        System.out.println("23. Exit");
        System.out.println("=".repeat(50));
    }
    
    private void handleBuyCrypto() {
        System.out.println("\n--- BUY CRYPTO ---");
        
        // Display available cryptos
        System.out.println("Available cryptocurrencies:");
        cryptoPriceService.getAllCryptos().forEach(crypto -> 
            System.out.printf("  %s (%s) - $%.2f%n", 
                crypto.getSymbol(), crypto.getName(), crypto.getCurrentPrice()));
        
        String symbol = getStringInput("Enter crypto symbol to buy: ").toUpperCase();
        BigDecimal quantity = getDecimalInput("Enter quantity to buy: ");
        
        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Quantity must be greater than 0.");
            return;
        }
        
        boolean success = tradingService.buyCrypto(symbol, quantity);
        if (success) {
            BigDecimal currentPrice = cryptoPriceService.getCurrentPrice(symbol);
            BigDecimal totalCost = quantity.multiply(currentPrice);
            System.out.printf("Successfully bought %.8f %s at $%.2f each.%n", quantity, symbol, currentPrice);
            System.out.printf("Total cost: $%.2f%n", totalCost);
        } else {
            System.out.println("Failed to buy crypto. Please check the symbol and try again.");
        }
    }
    
    private void handleSellCrypto() {
        System.out.println("\n--- SELL CRYPTO ---");
        
        List<Portfolio> portfolio = tradingService.getPortfolio();
        if (portfolio.isEmpty()) {
            System.out.println("Your portfolio is empty.");
            return;
        }
        
        System.out.println("Your current holdings:");
        portfolio.forEach(p -> 
            System.out.printf("  %s: %.8f (Avg: $%.2f, Current: $%.2f)%n", 
                p.getSymbol(), p.getQuantity(), p.getAvgBuyPrice(), 
                p.getCurrentValue().divide(p.getQuantity(), 2, BigDecimal.ROUND_HALF_UP)));
        
        String symbol = getStringInput("Enter crypto symbol to sell: ").toUpperCase();
        BigDecimal quantity = getDecimalInput("Enter quantity to sell: ");
        
        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Quantity must be greater than 0.");
            return;
        }
        
        boolean success = tradingService.sellCrypto(symbol, quantity);
        if (success) {
            BigDecimal currentPrice = cryptoPriceService.getCurrentPrice(symbol);
            BigDecimal totalValue = quantity.multiply(currentPrice);
            System.out.printf("Successfully sold %.8f %s at $%.2f each.%n", quantity, symbol, currentPrice);
            System.out.printf("Total value: $%.2f%n", totalValue);
        } else {
            System.out.println("Failed to sell crypto. Please check your holdings and try again.");
        }
    }
    
    private void handleViewPortfolio() {
        System.out.println("\n--- PORTFOLIO ---");
        
        List<Portfolio> portfolio = tradingService.getPortfolio();
        
        if (portfolio.isEmpty()) {
            System.out.println("Your portfolio is empty.");
            return;
        }
        
        System.out.printf("%-10s %-15s %-12s %-12s %-12s %-12s%n", 
            "Symbol", "Quantity", "Avg Price", "Current Price", "Value", "P&L");
        System.out.println("-".repeat(80));
        
        BigDecimal totalValue = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;
        
        for (Portfolio p : portfolio) {
            BigDecimal currentPrice = p.getCurrentValue().divide(p.getQuantity(), 2, BigDecimal.ROUND_HALF_UP);
            BigDecimal unrealizedPL = p.getUnrealizedProfitLoss();
            totalValue = totalValue.add(p.getCurrentValue());
            totalCost = totalCost.add(p.getAvgBuyPrice().multiply(p.getQuantity()));
            
            System.out.printf("%-10s %-15.8f $%-11.2f $%-11.2f $%-11.2f $%-11.2f%n",
                p.getSymbol(), p.getQuantity(), p.getAvgBuyPrice(), 
                currentPrice, p.getCurrentValue(), unrealizedPL);
        }
        
        System.out.println("-".repeat(80));
        BigDecimal totalPL = totalValue.subtract(totalCost);
        System.out.printf("Total Portfolio Value: $%.2f%n", totalValue);
        System.out.printf("Total Unrealized P&L: $%.2f%n", totalPL);
    }
    
    private void handleViewTransactionHistory() {
        System.out.println("\n--- TRANSACTION HISTORY ---");
        
        List<Transaction> transactions = tradingService.getTransactionHistory();
        
        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        
        System.out.printf("%-5s %-10s %-8s %-15s %-12s %-12s %-20s%n", 
            "ID", "Symbol", "Type", "Quantity", "Price", "Total", "Timestamp");
        System.out.println("-".repeat(90));
        
        for (Transaction t : transactions) {
            System.out.printf("%-5d %-10s %-8s %-15.8f $%-11.2f $%-11.2f %-20s%n",
                t.getId(), t.getSymbol(), t.getType(), t.getQuantity(), 
                t.getPrice(), t.getTotalValue(), t.getTimestamp());
        }
    }
    
    private void handleRefreshPrices() {
        System.out.println("\n--- REFRESH LIVE PRICES ---");
        System.out.println("Fetching latest crypto prices from CoinGecko API...");
        
        try {
            cryptoPriceService.fetchAndUpdatePrices();
            System.out.println("✅ Successfully updated crypto prices!");
            
            // Display updated prices
            System.out.println("\nUpdated Live Prices:");
            System.out.printf("%-12s %-20s %-15s %-20s%n", "Symbol", "Name", "Price (USD)", "Last Updated");
            System.out.println("-".repeat(70));
            
            cryptoPriceService.getAllCryptos().forEach(crypto -> 
                System.out.printf("%-12s %-20s $%-14.2f %-20s%n", 
                    crypto.getSymbol(), crypto.getName(), crypto.getCurrentPrice(), 
                    crypto.getLastUpdated().toString().substring(11, 19)));
                    
        } catch (Exception e) {
            System.out.println("❌ Error refreshing prices: " + e.getMessage());
            logger.error("Error refreshing prices: {}", e.getMessage());
        }
    }
    
    private String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
    
    private int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
    
    private BigDecimal getDecimalInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return new BigDecimal(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid decimal number.");
            }
        }
    }

    private void handlePortfolioAnalytics() {
        System.out.println("\n--- PORTFOLIO ANALYTICS DASHBOARD ---");

        Map<String, Object> dashboard = portfolioAnalyticsService.getPortfolioDashboard();

        System.out.printf("Total Portfolio Value: $%.2f%n", dashboard.get("totalValue"));
        System.out.printf("Total Unrealized P&L: $%.2f (%.2f%%)%n",
            dashboard.get("totalPnL"), dashboard.get("totalPnLPercent"));

        System.out.println("\nReal-time P&L by Asset:");
        @SuppressWarnings("unchecked")
        Map<String, BigDecimal> realTimePnL = (Map<String, BigDecimal>) dashboard.get("realTimePnL");
        realTimePnL.forEach((symbol, pnl) ->
            System.out.printf("  %s: $%.2f%n", symbol, pnl));

        System.out.println("\nTop 3 Best Performers (24h):");
        @SuppressWarnings("unchecked")
        List<Map.Entry<String, BigDecimal>> bestPerformers =
            (List<Map.Entry<String, BigDecimal>>) dashboard.get("bestPerformers24h");
        bestPerformers.forEach(entry ->
            System.out.printf("  %s: %.2f%%%n", entry.getKey(), entry.getValue()));

        System.out.println("\nTop 3 Worst Performers (24h):");
        @SuppressWarnings("unchecked")
        List<Map.Entry<String, BigDecimal>> worstPerformers =
            (List<Map.Entry<String, BigDecimal>>) dashboard.get("worstPerformers24h");
        worstPerformers.forEach(entry ->
            System.out.printf("  %s: %.2f%%%n", entry.getKey(), entry.getValue()));
    }

    private void handlePriceTrendGraph() {
        System.out.println("\n--- PRICE TREND GRAPH ---");

        System.out.println("Available cryptocurrencies:");
        cryptoPriceService.getAllCryptos().forEach(crypto ->
            System.out.printf("  %s (%s)%n", crypto.getSymbol(), crypto.getName()));

        String symbol = getStringInput("Enter crypto symbol for trend graph: ").toUpperCase();
        int days = getIntInput("Enter number of days for trend (1-30): ");

        if (days < 1 || days > 30) {
            System.out.println("Please enter a number between 1 and 30.");
            return;
        }

        String graph = portfolioAnalyticsService.generateTrendGraph(symbol, days);
        System.out.println(graph);
    }

    private void handlePriceAlerts() {
        System.out.println("\n--- PRICE ALERTS ---");
        System.out.println("1. Create Price Alert");
        System.out.println("2. View Active Alerts");
        System.out.println("3. Delete Alert");
        System.out.println("4. Back to Main Menu");

        int choice = getIntInput("Enter your choice: ");

        switch (choice) {
            case 1:
                handleCreateAlert();
                break;
            case 2:
                handleViewAlerts();
                break;
            case 3:
                handleDeleteAlert();
                break;
            case 4:
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private void handleCreateAlert() {
        System.out.println("\n--- CREATE PRICE ALERT ---");

        System.out.println("Available cryptocurrencies:");
        cryptoPriceService.getAllCryptos().forEach(crypto ->
            System.out.printf("  %s (%s) - $%.2f%n",
                crypto.getSymbol(), crypto.getName(), crypto.getCurrentPrice()));

        String symbol = getStringInput("Enter crypto symbol: ").toUpperCase();
        System.out.println("Alert types: ABOVE, BELOW");
        String alertType = getStringInput("Enter alert type: ").toUpperCase();
        BigDecimal targetPrice = getDecimalInput("Enter target price: ");

        if (!"ABOVE".equals(alertType) && !"BELOW".equals(alertType)) {
            System.out.println("Invalid alert type. Use ABOVE or BELOW.");
            return;
        }

        alertService.createPriceAlert(symbol, alertType, targetPrice);
        System.out.printf("✅ Created %s alert for %s at $%.2f%n", alertType, symbol, targetPrice);
    }

    private void handleViewAlerts() {
        System.out.println("\n--- ACTIVE PRICE ALERTS ---");

        var alerts = alertService.getActiveAlerts();
        if (alerts.isEmpty()) {
            System.out.println("No active alerts.");
            return;
        }

        System.out.printf("%-5s %-10s %-8s %-15s %-20s%n", "ID", "Symbol", "Type", "Target Price", "Created");
        System.out.println("-".repeat(70));

        for (var alert : alerts) {
            System.out.printf("%-5d %-10s %-8s $%-14.2f %-20s%n",
                alert.getId(), alert.getSymbol(), alert.getAlertType(),
                alert.getTargetPrice(), alert.getCreatedAt().toString().substring(0, 19));
        }
    }

    private void handleDeleteAlert() {
        handleViewAlerts();

        if (alertService.getActiveAlerts().isEmpty()) return;

        Long alertId = getLongInput("Enter alert ID to delete: ");
        alertService.deleteAlert(alertId);
        System.out.println("✅ Alert deleted.");
    }

    private void handleAutoTradingSettings() {
        System.out.println("\n--- AUTO TRADING SETTINGS ---");
        System.out.println("1. Configure Auto-Buy");
        System.out.println("2. Configure Auto-Rebalance");
        System.out.println("3. View Current Settings");
        System.out.println("4. Back to Main Menu");

        int choice = getIntInput("Enter your choice: ");

        switch (choice) {
            case 1:
                handleAutoBuySettings();
                break;
            case 2:
                handleAutoRebalanceSettings();
                break;
            case 3:
                handleViewAutoSettings();
                break;
            case 4:
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private void handleAutoBuySettings() {
        System.out.println("\n--- AUTO-BUY SETTINGS ---");
        System.out.printf("Current threshold: %.1f%%%n", autoTradingService.getAutoBuyThreshold().multiply(BigDecimal.valueOf(100)));
        System.out.printf("Current amount: %.4f BTC%n", autoTradingService.getAutoBuyAmount());
        System.out.printf("Status: %s%n", autoTradingService.isAutoBuyEnabled() ? "ENABLED" : "DISABLED");

        System.out.println("\n1. Set threshold percentage");
        System.out.println("2. Set buy amount");
        System.out.println("3. Enable/Disable auto-buy");
        System.out.println("4. Back");

        int choice = getIntInput("Enter your choice: ");

        switch (choice) {
            case 1:
                BigDecimal threshold = getDecimalInput("Enter threshold percentage (e.g., 5 for 5%): ");
                autoTradingService.setAutoBuyThreshold(threshold.divide(BigDecimal.valueOf(100)));
                System.out.println("✅ Threshold updated.");
                break;
            case 2:
                BigDecimal amount = getDecimalInput("Enter BTC amount to buy: ");
                autoTradingService.setAutoBuyAmount(amount);
                System.out.println("✅ Amount updated.");
                break;
            case 3:
                boolean enabled = !autoTradingService.isAutoBuyEnabled();
                autoTradingService.enableAutoBuy(enabled);
                System.out.printf("✅ Auto-buy %s.%n", enabled ? "enabled" : "disabled");
                break;
            case 4:
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private void handleAutoRebalanceSettings() {
        System.out.println("\n--- AUTO-REBALANCE SETTINGS ---");
        System.out.println("Target allocation: BTC 50%, ETH 30%, Others 20%");
        System.out.printf("Status: %s%n", autoTradingService.isAutoRebalanceEnabled() ? "ENABLED" : "DISABLED");

        System.out.println("\n1. Enable/Disable auto-rebalance");
        System.out.println("2. Back");

        int choice = getIntInput("Enter your choice: ");

        switch (choice) {
            case 1:
                boolean enabled = !autoTradingService.isAutoRebalanceEnabled();
                autoTradingService.enableAutoRebalance(enabled);
                System.out.printf("✅ Auto-rebalance %s.%n", enabled ? "enabled" : "disabled");
                break;
            case 2:
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private void handleViewAutoSettings() {
        System.out.println("\n--- CURRENT AUTO TRADING SETTINGS ---");
        System.out.println("Auto-Buy:");
        System.out.printf("  Threshold: %.1f%%%n", autoTradingService.getAutoBuyThreshold().multiply(BigDecimal.valueOf(100)));
        System.out.printf("  Amount: %.4f BTC%n", autoTradingService.getAutoBuyAmount());
        System.out.printf("  Status: %s%n", autoTradingService.isAutoBuyEnabled() ? "ENABLED" : "DISABLED");

        System.out.println("\nAuto-Rebalance:");
        System.out.println("  Target: BTC 50%, ETH 30%, Others 20%");
        System.out.printf("  Status: %s%n", autoTradingService.isAutoRebalanceEnabled() ? "ENABLED" : "DISABLED");
    }

    private Long getLongInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Long.parseLong(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private void handleMultiCurrencyPrices() {
        System.out.println("\n--- MULTI-CURRENCY PRICES ---");

        System.out.println("Supported currencies: USD, EUR, GBP, JPY, INR, CAD, AUD, CHF, CNY, KRW");
        String currency = getStringInput("Enter target currency: ").toUpperCase();

        if (!enhancedCryptoService.getSupportedCurrencies().contains(currency)) {
            System.out.println("Unsupported currency. Please choose from the list above.");
            return;
        }

        System.out.println("Fetching prices in " + currency + "...");
        Map<String, BigDecimal> prices = enhancedCryptoService.getPricesInCurrency(currency);

        if (prices.isEmpty()) {
            System.out.println("❌ Error fetching prices. Please try again.");
            return;
        }

        System.out.printf("%-12s %-20s %-15s%n", "Symbol", "Name", "Price (" + currency + ")");
        System.out.println("-".repeat(50));

        cryptoPriceService.getAllCryptos().forEach(crypto -> {
            String symbol = crypto.getSymbol();
            if (prices.containsKey(symbol)) {
                System.out.printf("%-12s %-20s %s%-14.2f%n",
                    symbol, crypto.getName(), currency + " ",
                    prices.get(symbol));
            }
        });
    }

    private void handleCompareExchanges() {
        System.out.println("\n--- COMPARE EXCHANGE PRICES ---");

        System.out.println("Available cryptocurrencies:");
        cryptoPriceService.getAllCryptos().forEach(crypto ->
            System.out.printf("  %s (%s)%n", crypto.getSymbol(), crypto.getName()));

        String symbol = getStringInput("Enter crypto symbol to compare: ").toUpperCase();

        System.out.println("Comparing prices across exchanges...");
        Map<String, Map<String, BigDecimal>> exchangePrices = enhancedCryptoService.compareExchangePrices(symbol);

        if (exchangePrices.isEmpty()) {
            System.out.println("❌ Error fetching exchange prices. Please try again.");
            return;
        }

        System.out.printf("%-12s %-15s %-15s %-15s%n", "Exchange", "Price (USD)", "Diff ($)", "Diff (%)");
        System.out.println("-".repeat(65));

        exchangePrices.forEach((exchange, data) -> {
            BigDecimal price = data.get("price");
            BigDecimal diff = data.get("diffFromMin");
            BigDecimal diffPercent = data.get("diffPercent");

            System.out.printf("%-12s $%-14.2f $%-14.2f %-14.2f%%%n",
                exchange, price, diff, diffPercent);
        });
    }

    private void handleCryptoNews() {
        System.out.println("\n--- CRYPTO NEWS ---");

        System.out.println("Fetching latest crypto news...");
        List<Map<String, Object>> news = enhancedCryptoService.getCryptoNews();

        if (news.isEmpty()) {
            System.out.println("❌ No news available at the moment.");
            return;
        }

        System.out.println("Latest Crypto News:");
        System.out.println("=".repeat(80));

        for (int i = 0; i < Math.min(10, news.size()); i++) {
            Map<String, Object> article = news.get(i);
            System.out.printf("%d. %s%n", i + 1, article.get("title"));
            System.out.printf("   Source: %s%n", article.get("source"));
            System.out.printf("   URL: %s%n", article.get("url"));
            System.out.println();
        }
    }

    private void handleSentimentAnalysis() {
        System.out.println("\n--- SENTIMENT ANALYSIS ---");

        System.out.println("Available cryptocurrencies:");
        cryptoPriceService.getAllCryptos().forEach(crypto ->
            System.out.printf("  %s (%s)%n", crypto.getSymbol(), crypto.getName()));

        String symbol = getStringInput("Enter crypto symbol for sentiment analysis: ").toUpperCase();

        Map<String, Object> sentiment = enhancedCryptoService.getSentimentAnalysis(symbol);

        System.out.println("\nSentiment Analysis for " + symbol + ":");
        System.out.println("=".repeat(40));
        System.out.printf("Sentiment: %s %s%n", sentiment.get("indicator"), sentiment.get("sentiment"));
        System.out.printf("24h Change: %.2f%%%n", sentiment.get("priceChange24h"));
        System.out.printf("7d Change: %.2f%%%n", sentiment.get("priceChange7d"));
    }

    private void handleSearchAndFilter() {
        System.out.println("\n--- SEARCH & FILTER ---");
        System.out.println("1. Search Cryptocurrencies");
        System.out.println("2. Filter by Price Range");
        System.out.println("3. Sort Cryptocurrencies");
        System.out.println("4. View Watchlist");
        System.out.println("5. Add to Watchlist");
        System.out.println("6. Remove from Watchlist");
        System.out.println("7. Top Gainers");
        System.out.println("8. Top Losers");
        System.out.println("9. Back to Main Menu");

        int choice = getIntInput("Enter your choice: ");

        switch (choice) {
            case 1:
                handleSearchCryptos();
                break;
            case 2:
                handleFilterByPrice();
                break;
            case 3:
                handleSortCryptos();
                break;
            case 4:
                handleViewWatchlist();
                break;
            case 5:
                handleAddToWatchlist();
                break;
            case 6:
                handleRemoveFromWatchlist();
                break;
            case 7:
                handleTopGainers();
                break;
            case 8:
                handleTopLosers();
                break;
            case 9:
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private void handleSearchCryptos() {
        String query = getStringInput("Enter search query (symbol or name): ");
        var results = searchFilterService.searchCryptos(query);

        if (results.isEmpty()) {
            System.out.println("No cryptocurrencies found.");
            return;
        }

        System.out.printf("%-10s %-20s %-15s %-15s%n", "Symbol", "Name", "Price", "24h Change");
        System.out.println("-".repeat(65));

        results.forEach(crypto -> {
            BigDecimal change = cryptoPriceService.getPriceChangePercent24h(crypto.getSymbol());
            System.out.printf("%-10s %-20s $%-14.2f %-14.2f%%%n",
                crypto.getSymbol(), crypto.getName(), crypto.getCurrentPrice(), change);
        });
    }

    private void handleFilterByPrice() {
        BigDecimal minPrice = getDecimalInput("Enter minimum price: ");
        BigDecimal maxPrice = getDecimalInput("Enter maximum price: ");

        var results = searchFilterService.filterByPriceRange(minPrice, maxPrice);

        if (results.isEmpty()) {
            System.out.println("No cryptocurrencies found in this price range.");
            return;
        }

        System.out.printf("Cryptocurrencies priced between $%.2f and $%.2f:%n", minPrice, maxPrice);
        results.forEach(crypto ->
            System.out.printf("%-10s %-20s $%.2f%n",
                crypto.getSymbol(), crypto.getName(), crypto.getCurrentPrice()));
    }

    private void handleSortCryptos() {
        System.out.println("Sort by: 1. Symbol  2. Name  3. Price");
        int sortChoice = getIntInput("Enter sort option: ");
        String sortBy = switch (sortChoice) {
            case 1 -> "symbol";
            case 2 -> "name";
            case 3 -> "price";
            default -> "symbol";
        };

        System.out.println("Order: 1. Ascending  2. Descending");
        int orderChoice = getIntInput("Enter order: ");
        String sortDir = orderChoice == 2 ? "desc" : "asc";

        var results = searchFilterService.sortCryptos(sortBy, sortDir);

        System.out.printf("Cryptocurrencies sorted by %s (%s):%n", sortBy, sortDir);
        results.forEach(crypto ->
            System.out.printf("%-10s %-20s $%.2f%n",
                crypto.getSymbol(), crypto.getName(), crypto.getCurrentPrice()));
    }

    private void handleViewWatchlist() {
        var watchlist = searchFilterService.getWatchlistCryptos();

        if (watchlist.isEmpty()) {
            System.out.println("Your watchlist is empty.");
            return;
        }

        System.out.println("Your Watchlist:");
        System.out.printf("%-10s %-20s %-15s %-15s%n", "Symbol", "Name", "Price", "24h Change");
        System.out.println("-".repeat(65));

        watchlist.forEach(crypto -> {
            BigDecimal change = cryptoPriceService.getPriceChangePercent24h(crypto.getSymbol());
            System.out.printf("%-10s %-20s $%-14.2f %-14.2f%%%n",
                crypto.getSymbol(), crypto.getName(), crypto.getCurrentPrice(), change);
        });
    }

    private void handleAddToWatchlist() {
        System.out.println("Available cryptocurrencies:");
        cryptoPriceService.getAllCryptos().forEach(crypto ->
            System.out.printf("  %s (%s)%n", crypto.getSymbol(), crypto.getName()));

        String symbol = getStringInput("Enter symbol to add to watchlist: ").toUpperCase();

        boolean success = searchFilterService.addToWatchlist(symbol);
        if (success) {
            System.out.println("✅ Added " + symbol + " to watchlist.");
        } else {
            System.out.println("❌ Failed to add " + symbol + " to watchlist. It may already be there or not exist.");
        }
    }

    private void handleRemoveFromWatchlist() {
        handleViewWatchlist();

        if (searchFilterService.getWatchlistCryptos().isEmpty()) return;

        String symbol = getStringInput("Enter symbol to remove from watchlist: ").toUpperCase();

        boolean success = searchFilterService.removeFromWatchlist(symbol);
        if (success) {
            System.out.println("✅ Removed " + symbol + " from watchlist.");
        } else {
            System.out.println("❌ " + symbol + " not found in watchlist.");
        }
    }

    private void handleTopGainers() {
        int limit = getIntInput("How many top gainers to show? ");
        var gainers = searchFilterService.getTopGainers(limit);

        System.out.println("Top " + limit + " Gainers (24h):");
        System.out.printf("%-10s %-20s %-15s %-15s%n", "Symbol", "Name", "Price", "Change %");
        System.out.println("-".repeat(65));

        gainers.forEach(crypto -> {
            BigDecimal change = cryptoPriceService.getPriceChangePercent24h(crypto.getSymbol());
            System.out.printf("%-10s %-20s $%-14.2f %-14.2f%%%n",
                crypto.getSymbol(), crypto.getName(), crypto.getCurrentPrice(), change);
        });
    }

    private void handleTopLosers() {
        int limit = getIntInput("How many top losers to show? ");
        var losers = searchFilterService.getTopLosers(limit);

        System.out.println("Top " + limit + " Losers (24h):");
        System.out.printf("%-10s %-20s %-15s %-15s%n", "Symbol", "Name", "Price", "Change %");
        System.out.println("-".repeat(65));

        losers.forEach(crypto -> {
            BigDecimal change = cryptoPriceService.getPriceChangePercent24h(crypto.getSymbol());
            System.out.printf("%-10s %-20s $%-14.2f %-14.2f%%%n",
                crypto.getSymbol(), crypto.getName(), crypto.getCurrentPrice(),
                cryptoPriceService.getPriceChangePercent24h(crypto.getSymbol()));
        });
    }

    private void handleInteractiveCommands() {
        System.out.println("\n--- INTERACTIVE COMMAND MODE ---");
        System.out.println("Type commands like: buy BTC 0.1, sell ETH 1.0, portfolio, price BTC, help");
        System.out.println("Type 'exit' to return to main menu.\n");

        while (true) {
            String command = getStringInput("Command> ");
            if ("exit".equalsIgnoreCase(command.trim())) {
                break;
            }

            String result = interactiveCommandService.processCommand(command);
            System.out.println(result);
            System.out.println();
        }
    }

    private void handleWalletManagement() {
        System.out.println("\n--- WALLET MANAGEMENT ---");
        System.out.println("1. View Wallet Balance");
        System.out.println("2. Deposit Funds");
        System.out.println("3. Withdraw Funds");
        System.out.println("4. Back to Main Menu");

        int choice = getIntInput("Enter your choice: ");

        switch (choice) {
            case 1:
                BigDecimal balance = tradingService.getWalletBalance();
                System.out.printf("Current wallet balance: $%.2f%n", balance);
                break;
            case 2:
                BigDecimal depositAmount = getDecimalInput("Enter amount to deposit: ");
                boolean depositSuccess = tradingService.depositToWallet(depositAmount);
                if (depositSuccess) {
                    System.out.printf("✅ Deposited $%.2f successfully.%n", depositAmount);
                } else {
                    System.out.println("❌ Deposit failed.");
                }
                break;
            case 3:
                BigDecimal withdrawAmount = getDecimalInput("Enter amount to withdraw: ");
                boolean withdrawSuccess = tradingService.withdrawFromWallet(withdrawAmount);
                if (withdrawSuccess) {
                    System.out.printf("✅ Withdrew $%.2f successfully.%n", withdrawAmount);
                } else {
                    System.out.println("❌ Withdrawal failed. Insufficient balance.");
                }
                break;
            case 4:
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private void handlePortfolioHistory() {
        System.out.println("\n--- PORTFOLIO HISTORY ---");
        System.out.println("1. View All Snapshots");
        System.out.println("2. View Last 30 Days");
        System.out.println("3. Create Manual Snapshot");
        System.out.println("4. Back to Main Menu");

        int choice = getIntInput("Enter your choice: ");

        switch (choice) {
            case 1:
                var allSnapshots = portfolioSnapshotService.getPortfolioHistory();
                if (allSnapshots.isEmpty()) {
                    System.out.println("No portfolio snapshots available.");
                } else {
                    System.out.printf("%-5s %-15s %-15s %-15s %-20s%n",
                        "ID", "Total Value", "Total P&L", "P&L %", "Date");
                    System.out.println("-".repeat(75));
                    allSnapshots.forEach(snapshot ->
                        System.out.printf("%-5d $%-14.2f $%-14.2f %-14.2f %-20s%n",
                            snapshot.getId(), snapshot.getTotalValue(), snapshot.getTotalPnL(),
                            snapshot.getTotalPnLPercent(),
                            snapshot.getSnapshotDate().toString().substring(0, 19)));
                }
                break;
            case 2:
                var recentSnapshots = portfolioSnapshotService.getPortfolioHistorySinceDays(30);
                if (recentSnapshots.isEmpty()) {
                    System.out.println("No snapshots in the last 30 days.");
                } else {
                    System.out.println("Portfolio snapshots for the last 30 days:");
                    recentSnapshots.forEach(snapshot ->
                        System.out.printf("%s: Value=$%.2f, P&L=$%.2f (%.2f%%)%n",
                            snapshot.getSnapshotDate().toLocalDate(),
                            snapshot.getTotalValue(), snapshot.getTotalPnL(),
                            snapshot.getTotalPnLPercent()));
                }
                break;
            case 3:
                portfolioSnapshotService.createManualSnapshot();
                System.out.println("✅ Manual portfolio snapshot created.");
                break;
            case 4:
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private void handleUserAccount() {
        System.out.println("\n--- USER ACCOUNT MANAGEMENT ---");
        System.out.println("1. Register New User");
        System.out.println("2. Login");
        System.out.println("3. Change Password");
        System.out.println("4. Update Profile");
        System.out.println("5. Back to Main Menu");

        int choice = getIntInput("Enter your choice: ");

        switch (choice) {
            case 1:
                handleUserRegistration();
                break;
            case 2:
                handleUserLogin();
                break;
            case 3:
                handlePasswordChange();
                break;
            case 4:
                handleProfileUpdate();
                break;
            case 5:
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private void handleUserRegistration() {
        System.out.println("\n--- USER REGISTRATION ---");

        String username = getStringInput("Enter username: ");
        if (!userService.isUsernameAvailable(username)) {
            System.out.println("❌ Username already taken.");
            return;
        }

        String email = getStringInput("Enter email: ");
        if (!userService.isEmailAvailable(email)) {
            System.out.println("❌ Email already registered.");
            return;
        }

        String password = getStringInput("Enter password: ");
        String confirmPassword = getStringInput("Confirm password: ");

        if (!password.equals(confirmPassword)) {
            System.out.println("❌ Passwords do not match.");
            return;
        }

        try {
            userService.registerUser(username, password, email);
            System.out.println("✅ User registered successfully!");
        } catch (Exception e) {
            System.out.println("❌ Registration failed: " + e.getMessage());
        }
    }

    private void handleUserLogin() {
        System.out.println("\n--- USER LOGIN ---");

        String username = getStringInput("Enter username: ");
        String password = getStringInput("Enter password: ");

        try {
            var user = userService.authenticateUser(username, password);
            if (user.isPresent()) {
                System.out.println("✅ Login successful! Welcome, " + username);
            } else {
                System.out.println("❌ Invalid username or password.");
            }
        } catch (Exception e) {
            System.out.println("❌ Login failed: " + e.getMessage());
        }
    }

    private void handlePasswordChange() {
        System.out.println("\n--- CHANGE PASSWORD ---");

        String username = getStringInput("Enter your username: ");
        String oldPassword = getStringInput("Enter current password: ");
        String newPassword = getStringInput("Enter new password: ");
        String confirmPassword = getStringInput("Confirm new password: ");

        if (!newPassword.equals(confirmPassword)) {
            System.out.println("❌ New passwords do not match.");
            return;
        }

        try {
            userService.changePassword(username, oldPassword, newPassword);
            System.out.println("✅ Password changed successfully!");
        } catch (Exception e) {
            System.out.println("❌ Password change failed: " + e.getMessage());
        }
    }

    private void handleProfileUpdate() {
        System.out.println("\n--- UPDATE PROFILE ---");

        String username = getStringInput("Enter your username: ");
        String newEmail = getStringInput("Enter new email: ");

        try {
            userService.updateUserProfile(username, newEmail);
            System.out.println("✅ Profile updated successfully!");
        } catch (Exception e) {
            System.out.println("❌ Profile update failed: " + e.getMessage());
        }
    }

    private void handleExportData() {
        System.out.println("\n--- EXPORT DATA ---");
        System.out.println("1. Export Portfolio to CSV");
        System.out.println("2. Export Transactions to CSV");
        System.out.println("3. Export Portfolio to JSON");
        System.out.println("4. Export Performance Report");
        System.out.println("5. Back to Main Menu");

        int choice = getIntInput("Enter your choice: ");

        String filename = null;
        switch (choice) {
            case 1:
                filename = exportService.exportPortfolioToCSV();
                break;
            case 2:
                filename = exportService.exportTransactionsToCSV();
                break;
            case 3:
                filename = exportService.exportPortfolioToJSON();
                break;
            case 4:
                filename = exportService.exportPerformanceReport();
                break;
            case 5:
                return;
            default:
                System.out.println("Invalid choice.");
                return;
        }

        if (filename != null) {
            System.out.println("✅ Data exported successfully to: " + filename);
        } else {
            System.out.println("❌ Export failed. Please try again.");
        }
    }

    private void handleAIInsights() {
        System.out.println("\n--- AI INSIGHTS ---");
        System.out.println("1. Buy Recommendations");
        System.out.println("2. Risk Assessment");
        System.out.println("3. Trading Signals");
        System.out.println("4. Market Sentiment");
        System.out.println("5. Sentiment Analysis for Asset");
        System.out.println("6. Back to Main Menu");

        int choice = getIntInput("Enter your choice: ");

        switch (choice) {
            case 1:
                handleBuyRecommendations();
                break;
            case 2:
                handleRiskAssessment();
                break;
            case 3:
                handleTradingSignals();
                break;
            case 4:
                handleMarketSentiment();
                break;
            case 5:
                handleAssetSentiment();
                break;
            case 6:
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private void handleBuyRecommendations() {
        System.out.println("\n--- AI BUY RECOMMENDATIONS ---");

        var recommendations = aiService.getBuyRecommendations();

        if (recommendations.isEmpty()) {
            System.out.println("No buy recommendations available at this time.");
            return;
        }

        System.out.println("Top 5 Cryptocurrency Buy Recommendations:");
        System.out.printf("%-5s %-10s %-15s %-15s %-25s%n", "Rank", "Symbol", "Price", "24h Change", "Reason");
        System.out.println("-".repeat(75));

        for (int i = 0; i < recommendations.size(); i++) {
            var rec = recommendations.get(i);
            System.out.printf("%-5d %-10s $%-14.2f %-14.2f %-25s%n",
                i + 1,
                rec.get("symbol"),
                rec.get("currentPrice"),
                rec.get("priceChange24h"),
                rec.get("reason"));
        }
    }

    private void handleRiskAssessment() {
        System.out.println("\n--- PORTFOLIO RISK ASSESSMENT ---");

        var riskAnalysis = aiService.calculateRiskScore();

        System.out.printf("Risk Score: %.2f (%s)%n",
            riskAnalysis.get("riskScore"), riskAnalysis.get("riskLevel"));
        System.out.printf("Portfolio Size: %d assets%n", riskAnalysis.get("portfolioSize"));
        System.out.printf("High Volatility Assets: %d%n", riskAnalysis.get("highVolatilityCount"));

        System.out.println("\nRecommendations:");
        @SuppressWarnings("unchecked")
        List<String> recommendations = (List<String>) riskAnalysis.get("recommendations");
        for (String rec : recommendations) {
            System.out.println("• " + rec);
        }
    }

    private void handleTradingSignals() {
        System.out.println("\n--- TRADING SIGNALS ---");

        var signals = aiService.getTradingSignals();

        System.out.println("Buy Signals:");
        @SuppressWarnings("unchecked")
        List<String> buySignals = (List<String>) signals.get("buySignals");
        if (buySignals.isEmpty()) {
            System.out.println("  No buy signals at this time.");
        } else {
            buySignals.forEach(signal -> System.out.println("  🟢 " + signal));
        }

        System.out.println("\nSell Signals:");
        @SuppressWarnings("unchecked")
        List<String> sellSignals = (List<String>) signals.get("sellSignals");
        if (sellSignals.isEmpty()) {
            System.out.println("  No sell signals at this time.");
        } else {
            sellSignals.forEach(signal -> System.out.println("  🔴 " + signal));
        }
    }

    private void handleMarketSentiment() {
        System.out.println("\n--- MARKET SENTIMENT ---");

        var sentiment = aiService.getMarketSentiment();

        System.out.printf("Overall Market Sentiment: %s%n", sentiment.get("marketSentiment"));
        System.out.printf("Average 24h Change: %.2f%%%n", sentiment.get("averageChange"));
        System.out.printf("Assets Up: %d%n", sentiment.get("positiveCount"));
        System.out.printf("Assets Down: %d%n", sentiment.get("negativeCount"));
        System.out.printf("Total Assets Tracked: %d%n", sentiment.get("totalAssets"));
    }

    private void handleAssetSentiment() {
        System.out.println("\n--- ASSET SENTIMENT ANALYSIS ---");

        System.out.println("Available cryptocurrencies:");
        cryptoPriceService.getAllCryptos().forEach(crypto ->
            System.out.printf("  %s (%s)%n", crypto.getSymbol(), crypto.getName()));

        String symbol = getStringInput("Enter crypto symbol for sentiment analysis: ").toUpperCase();

        var sentiment = aiService.getSentimentAnalysis(symbol);

        System.out.printf("\nSentiment Analysis for %s:%n", symbol);
        System.out.println("=".repeat(40));
        System.out.printf("Sentiment: %s %s%n", sentiment.get("indicator"), sentiment.get("sentiment"));
        System.out.printf("24h Change: %.2f%%%n", sentiment.get("priceChange24h"));
        System.out.printf("7d Change: %.2f%%%n", sentiment.get("priceChange7d"));
    }

    private void handleBackupAndRestore() {
        System.out.println("\n--- BACKUP & RESTORE ---");
        System.out.println("1. Create Full Backup");
        System.out.println("2. List Available Backups");
        System.out.println("3. Restore from Backup");
        System.out.println("4. Export for Cloud Storage");
        System.out.println("5. Cleanup Old Backups");
        System.out.println("6. Back to Main Menu");

        int choice = getIntInput("Enter your choice: ");

        switch (choice) {
            case 1:
                String backupDir = backupService.createFullBackup();
                if (backupDir != null) {
                    System.out.println("✅ Full backup created: " + backupDir);
                } else {
                    System.out.println("❌ Backup failed.");
                }
                break;
            case 2:
                var backups = backupService.listAvailableBackups();
                if (backups.isEmpty()) {
                    System.out.println("No backups available.");
                } else {
                    System.out.println("Available backups:");
                    backups.forEach(backup -> System.out.println("  " + backup));
                }
                break;
            case 3:
                var availableBackups = backupService.listAvailableBackups();
                if (availableBackups.isEmpty()) {
                    System.out.println("No backups available for restore.");
                } else {
                    System.out.println("Available backups:");
                    for (int i = 0; i < availableBackups.size(); i++) {
                        System.out.printf("%d. %s%n", i + 1, availableBackups.get(i));
                    }
                    int backupChoice = getIntInput("Enter backup number to restore: ");
                    if (backupChoice > 0 && backupChoice <= availableBackups.size()) {
                        String selectedBackup = availableBackups.get(backupChoice - 1);
                        boolean success = backupService.restoreFromBackup(selectedBackup);
                        if (success) {
                            System.out.println("✅ Restore completed successfully.");
                        } else {
                            System.out.println("❌ Restore failed.");
                        }
                    } else {
                        System.out.println("Invalid backup selection.");
                    }
                }
                break;
            case 4:
                String cloudExport = backupService.exportDataToCloudFormat();
                if (cloudExport != null) {
                    System.out.println("✅ Cloud export created: " + cloudExport);
                } else {
                    System.out.println("❌ Cloud export failed.");
                }
                break;
            case 5:
                int keepLastN = getIntInput("How many recent backups to keep? ");
                boolean cleanupSuccess = backupService.cleanupOldBackups(keepLastN);
                if (cleanupSuccess) {
                    System.out.println("✅ Old backups cleaned up successfully.");
                } else {
                    System.out.println("❌ Cleanup failed.");
                }
                break;
            case 6:
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }
}
