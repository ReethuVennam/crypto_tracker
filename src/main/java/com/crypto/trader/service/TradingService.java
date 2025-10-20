package com.crypto.trader.service;

import com.crypto.trader.entity.Portfolio;
import com.crypto.trader.entity.Transaction;
import com.crypto.trader.entity.Wallet;
import com.crypto.trader.repository.PortfolioRepository;
import com.crypto.trader.repository.TransactionRepository;
import com.crypto.trader.repository.WalletRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
public class TradingService {
    
    private static final Logger logger = LogManager.getLogger(TradingService.class);
    
    @Autowired
    private PortfolioRepository portfolioRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private CryptoPriceService cryptoPriceService;
    
    @Transactional
    public boolean buyCrypto(String symbol, BigDecimal quantity) {
        try {
            logger.info("Attempting to buy {} {} at current market price", quantity, symbol);

            BigDecimal currentPrice = cryptoPriceService.getCurrentPrice(symbol);
            if (currentPrice.compareTo(BigDecimal.ZERO) <= 0) {
                logger.error("Unable to get current price for {}", symbol);
                return false;
            }

            // Apply transaction fee (0.2%)
            BigDecimal transactionFee = currentPrice.multiply(quantity).multiply(BigDecimal.valueOf(0.002));
            BigDecimal totalCost = currentPrice.multiply(quantity).add(transactionFee);

            // Check wallet balance
            Wallet wallet = getOrCreateWallet();
            if (!wallet.hasSufficientBalance(totalCost)) {
                logger.error("Insufficient wallet balance. Required: ${}, Available: ${}", totalCost, wallet.getBalance());
                return false;
            }

            // Deduct from wallet
            wallet.withdraw(totalCost);
            walletRepository.save(wallet);

            // Create transaction record
            Transaction transaction = new Transaction(symbol.toUpperCase(), Transaction.TransactionType.BUY, quantity, currentPrice);
            transactionRepository.save(transaction);

            // Update or create portfolio entry
            Optional<Portfolio> existingPortfolio = portfolioRepository.findBySymbol(symbol.toUpperCase());

            if (existingPortfolio.isPresent()) {
                Portfolio portfolio = existingPortfolio.get();
                BigDecimal newQuantity = portfolio.getQuantity().add(quantity);
                BigDecimal totalCostWithoutFee = portfolio.getAvgBuyPrice().multiply(portfolio.getQuantity())
                        .add(currentPrice.multiply(quantity));
                BigDecimal newAvgPrice = totalCostWithoutFee.divide(newQuantity, 8, RoundingMode.HALF_UP);

                portfolio.setQuantity(newQuantity);
                portfolio.setAvgBuyPrice(newAvgPrice);
                portfolio.setCurrentValue(newQuantity.multiply(currentPrice));
                portfolioRepository.save(portfolio);

                logger.info("Updated portfolio: {} {} at avg price ${}", newQuantity, symbol, newAvgPrice);
            } else {
                Portfolio newPortfolio = new Portfolio(symbol.toUpperCase(), quantity, currentPrice);
                newPortfolio.setCurrentValue(quantity.multiply(currentPrice));
                portfolioRepository.save(newPortfolio);

                logger.info("Created new portfolio entry: {} {} at price ${}", quantity, symbol, currentPrice);
            }

            logger.info("Transaction fee: ${}, Total cost: ${}", transactionFee, totalCost);
            return true;
        } catch (Exception e) {
            logger.error("Error buying crypto {}: {}", symbol, e.getMessage());
            return false;
        }
    }
    
    @Transactional
    public boolean sellCrypto(String symbol, BigDecimal quantity) {
        try {
            logger.info("Attempting to sell {} {}", quantity, symbol);

            Optional<Portfolio> portfolioOpt = portfolioRepository.findBySymbol(symbol.toUpperCase());
            if (portfolioOpt.isEmpty()) {
                logger.error("No portfolio entry found for {}", symbol);
                return false;
            }

            Portfolio portfolio = portfolioOpt.get();
            if (portfolio.getQuantity().compareTo(quantity) < 0) {
                logger.error("Insufficient quantity. Available: {}, Requested: {}", portfolio.getQuantity(), quantity);
                return false;
            }

            BigDecimal currentPrice = cryptoPriceService.getCurrentPrice(symbol);
            if (currentPrice.compareTo(BigDecimal.ZERO) <= 0) {
                logger.error("Unable to get current price for {}", symbol);
                return false;
            }

            // Apply transaction fee (0.2%)
            BigDecimal transactionFee = currentPrice.multiply(quantity).multiply(BigDecimal.valueOf(0.002));
            BigDecimal totalReceived = currentPrice.multiply(quantity).subtract(transactionFee);

            // Add to wallet
            Wallet wallet = getOrCreateWallet();
            wallet.deposit(totalReceived);
            walletRepository.save(wallet);

            // Create transaction record
            Transaction transaction = new Transaction(symbol.toUpperCase(), Transaction.TransactionType.SELL, quantity, currentPrice);
            transactionRepository.save(transaction);

            // Update portfolio
            BigDecimal newQuantity = portfolio.getQuantity().subtract(quantity);
            if (newQuantity.compareTo(BigDecimal.ZERO) == 0) {
                // Remove portfolio entry if quantity becomes zero
                portfolioRepository.delete(portfolio);
                logger.info("Sold all {} holdings. Portfolio entry removed.", symbol);
            } else {
                portfolio.setQuantity(newQuantity);
                portfolio.setCurrentValue(newQuantity.multiply(currentPrice));
                portfolioRepository.save(portfolio);
                logger.info("Updated portfolio: {} {} remaining", newQuantity, symbol);
            }

            logger.info("Transaction fee: ${}, Total received: ${}", transactionFee, totalReceived);
            return true;
        } catch (Exception e) {
            logger.error("Error selling crypto {}: {}", symbol, e.getMessage());
            return false;
        }
    }
    
    public List<Portfolio> getPortfolio() {
        List<Portfolio> portfolios = portfolioRepository.findAll();
        
        // Update current values with latest prices
        for (Portfolio portfolio : portfolios) {
            BigDecimal currentPrice = cryptoPriceService.getCurrentPrice(portfolio.getSymbol());
            portfolio.setCurrentValue(portfolio.getQuantity().multiply(currentPrice));
        }
        
        return portfolios;
    }
    
    public List<Transaction> getTransactionHistory() {
        return transactionRepository.findAllByOrderByTimestampDesc();
    }
    
    public List<Transaction> getTransactionHistory(String symbol) {
        return transactionRepository.findBySymbolOrderByTimestampDesc(symbol.toUpperCase());
    }
    
    public BigDecimal getTotalPortfolioValue() {
        List<Portfolio> portfolios = getPortfolio();
        return portfolios.stream()
                .map(Portfolio::getCurrentValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Wallet getOrCreateWallet() {
        Wallet wallet = walletRepository.getMainWallet();
        if (wallet == null) {
            wallet = new Wallet();
            walletRepository.save(wallet);
            logger.info("Created new wallet with balance: ${}", wallet.getBalance());
        }
        return wallet;
    }

    public BigDecimal getWalletBalance() {
        Wallet wallet = getOrCreateWallet();
        return wallet.getBalance();
    }

    public boolean depositToWallet(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) return false;

        Wallet wallet = getOrCreateWallet();
        wallet.deposit(amount);
        walletRepository.save(wallet);
        logger.info("Deposited ${} to wallet. New balance: ${}", amount, wallet.getBalance());
        return true;
    }

    public boolean withdrawFromWallet(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) return false;

        Wallet wallet = getOrCreateWallet();
        boolean success = wallet.withdraw(amount);
        if (success) {
            walletRepository.save(wallet);
            logger.info("Withdrew ${} from wallet. New balance: ${}", amount, wallet.getBalance());
        }
        return success;
    }
}

