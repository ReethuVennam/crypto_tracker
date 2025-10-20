package com.crypto.trader.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Service
public class InteractiveCommandService {

    private static final Logger logger = LogManager.getLogger(InteractiveCommandService.class);

    @Autowired
    private TradingService tradingService;

    @Autowired
    private CryptoPriceService cryptoPriceService;

    @Autowired
    private PortfolioAnalyticsService portfolioAnalyticsService;

    @Autowired
    private SearchFilterService searchFilterService;

    public String processCommand(String command) {
        try {
            String[] parts = command.trim().split("\\s+");
            if (parts.length == 0) return "Empty command";

            String action = parts[0].toLowerCase();

            switch (action) {
                case "buy":
                    return handleBuyCommand(parts);
                case "sell":
                    return handleSellCommand(parts);
                case "portfolio":
                    return handlePortfolioCommand(parts);
                case "price":
                    return handlePriceCommand(parts);
                case "search":
                    return handleSearchCommand(parts);
                case "watchlist":
                    return handleWatchlistCommand(parts);
                case "alert":
                    return handleAlertCommand(parts);
                case "help":
                    return getHelpText();
                default:
                    return "Unknown command: " + action + ". Type 'help' for available commands.";
            }
        } catch (Exception e) {
            logger.error("Error processing command: {}", command, e);
            return "Error processing command: " + e.getMessage();
        }
    }

    private String handleBuyCommand(String[] parts) {
        if (parts.length < 3) return "Usage: buy <symbol> <quantity>";
        String symbol = parts[1].toUpperCase();
        BigDecimal quantity = new BigDecimal(parts[2]);

        boolean success = tradingService.buyCrypto(symbol, quantity);
        if (success) {
            BigDecimal price = cryptoPriceService.getCurrentPrice(symbol);
            BigDecimal total = quantity.multiply(price);
            return String.format("✅ Bought %.8f %s at $%.2f each. Total: $%.2f", quantity, symbol, price, total);
        } else {
            return "❌ Failed to buy " + symbol;
        }
    }

    private String handleSellCommand(String[] parts) {
        if (parts.length < 3) return "Usage: sell <symbol> <quantity>";
        String symbol = parts[1].toUpperCase();
        BigDecimal quantity = new BigDecimal(parts[2]);

        boolean success = tradingService.sellCrypto(symbol, quantity);
        if (success) {
            BigDecimal price = cryptoPriceService.getCurrentPrice(symbol);
            BigDecimal total = quantity.multiply(price);
            return String.format("✅ Sold %.8f %s at $%.2f each. Total: $%.2f", quantity, symbol, price, total);
        } else {
            return "❌ Failed to sell " + symbol;
        }
    }

    private String handlePortfolioCommand(String[] parts) {
        var portfolio = tradingService.getPortfolio();
        if (portfolio.isEmpty()) return "Portfolio is empty";

        StringBuilder sb = new StringBuilder();
        sb.append("Portfolio Summary:\n");
        sb.append("-".repeat(60)).append("\n");

        BigDecimal totalValue = BigDecimal.ZERO;
        BigDecimal totalPnL = BigDecimal.ZERO;

        for (var p : portfolio) {
            BigDecimal currentPrice = p.getCurrentValue().divide(p.getQuantity(), 2, BigDecimal.ROUND_HALF_UP);
            BigDecimal pnl = p.getUnrealizedProfitLoss();
            totalValue = totalValue.add(p.getCurrentValue());
            totalPnL = totalPnL.add(pnl);

            sb.append(String.format("%-10s %-12.8f $%-10.2f $%-10.2f $%-10.2f\n",
                p.getSymbol(), p.getQuantity(), p.getAvgBuyPrice(), currentPrice, pnl));
        }

        sb.append("-".repeat(60)).append("\n");
        sb.append(String.format("Total Value: $%.2f | Total P&L: $%.2f", totalValue, totalPnL));

        return sb.toString();
    }

    private String handlePriceCommand(String[] parts) {
        if (parts.length < 2) return "Usage: price <symbol>";
        String symbol = parts[1].toUpperCase();

        BigDecimal price = cryptoPriceService.getCurrentPrice(symbol);
        if (price.compareTo(BigDecimal.ZERO) <= 0) return "Price not available for " + symbol;

        BigDecimal change24h = cryptoPriceService.getPriceChangePercent24h(symbol);
        String changeIndicator = change24h.compareTo(BigDecimal.ZERO) >= 0 ? "📈" : "📉";

        return String.format("%s Price: $%.2f %s %.2f%% (24h)", symbol, price, changeIndicator, change24h);
    }

    private String handleSearchCommand(String[] parts) {
        if (parts.length < 2) return "Usage: search <query>";
        String query = String.join(" ", Arrays.copyOfRange(parts, 1, parts.length));

        var results = searchFilterService.searchCryptos(query);
        if (results.isEmpty()) return "No cryptocurrencies found matching: " + query;

        StringBuilder sb = new StringBuilder();
        sb.append("Search Results:\n");
        results.forEach(crypto ->
            sb.append(String.format("%-10s %-20s $%.2f\n",
                crypto.getSymbol(), crypto.getName(), crypto.getCurrentPrice())));

        return sb.toString();
    }

    private String handleWatchlistCommand(String[] parts) {
        if (parts.length < 2) {
            // Show watchlist
            var watchlist = searchFilterService.getWatchlistCryptos();
            if (watchlist.isEmpty()) return "Watchlist is empty";

            StringBuilder sb = new StringBuilder("Watchlist:\n");
            watchlist.forEach(crypto ->
                sb.append(String.format("%-10s %-20s $%.2f\n",
                    crypto.getSymbol(), crypto.getName(), crypto.getCurrentPrice())));
            return sb.toString();
        }

        String subCommand = parts[1].toLowerCase();
        if (parts.length < 3) return "Usage: watchlist add <symbol> | watchlist remove <symbol>";

        String symbol = parts[2].toUpperCase();

        switch (subCommand) {
            case "add":
                boolean added = searchFilterService.addToWatchlist(symbol);
                return added ? "✅ Added " + symbol + " to watchlist" : "❌ Failed to add " + symbol + " to watchlist";
            case "remove":
                boolean removed = searchFilterService.removeFromWatchlist(symbol);
                return removed ? "✅ Removed " + symbol + " from watchlist" : "❌ " + symbol + " not in watchlist";
            default:
                return "Usage: watchlist add <symbol> | watchlist remove <symbol>";
        }
    }

    private String handleAlertCommand(String[] parts) {
        if (parts.length < 4) return "Usage: alert <symbol> <above|below> <price>";
        String symbol = parts[1].toUpperCase();
        String type = parts[2].toUpperCase();
        BigDecimal price = new BigDecimal(parts[3]);

        if (!"ABOVE".equals(type) && !"BELOW".equals(type)) {
            return "Alert type must be 'above' or 'below'";
        }

        // This would need AlertService integration
        return String.format("Alert feature not yet implemented. Would create %s alert for %s at $%.2f", type, symbol, price);
    }

    private String getHelpText() {
        return """
            Available Commands:
            buy <symbol> <quantity>     - Buy cryptocurrency
            sell <symbol> <quantity>    - Sell cryptocurrency
            portfolio                   - View portfolio summary
            price <symbol>             - Get current price
            search <query>             - Search cryptocurrencies
            watchlist                   - Show watchlist
            watchlist add <symbol>     - Add to watchlist
            watchlist remove <symbol>  - Remove from watchlist
            alert <symbol> <above|below> <price> - Create price alert
            help                        - Show this help
            """;
    }
}