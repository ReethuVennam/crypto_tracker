package com.crypto.trader.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import com.crypto.trader.repository.CryptoMasterRepository;
import com.crypto.trader.repository.PortfolioRepository;
import com.crypto.trader.repository.TransactionRepository;

@Component
public class DatabaseVerifier implements CommandLineRunner {
    
    @Autowired
    private CryptoMasterRepository cryptoMasterRepository;
    
    @Autowired
    private PortfolioRepository portfolioRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Override
    public void run(String... args) throws Exception {
        // Only run verification if --verify-db argument is passed
        if (args.length > 0 && "--verify-db".equals(args[0])) {
            verifyDatabase();
        }
    }
    
    private void verifyDatabase() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("           DATABASE VERIFICATION");
        System.out.println("=".repeat(50));
        
        // Check crypto_master table
        long cryptoCount = cryptoMasterRepository.count();
        System.out.println("Crypto Master Records: " + cryptoCount);
        
        if (cryptoCount > 0) {
            System.out.println("Sample Crypto Data:");
            cryptoMasterRepository.findAll().forEach(crypto -> 
                System.out.printf("  %s (%s) - $%.2f%n", 
                    crypto.getSymbol(), crypto.getName(), crypto.getCurrentPrice()));
        }
        
        // Check portfolio table
        long portfolioCount = portfolioRepository.count();
        System.out.println("\nPortfolio Records: " + portfolioCount);
        
        if (portfolioCount > 0) {
            System.out.println("Portfolio Holdings:");
            portfolioRepository.findAll().forEach(portfolio -> 
                System.out.printf("  %s: %.8f @ $%.2f avg%n", 
                    portfolio.getSymbol(), portfolio.getQuantity(), portfolio.getAvgBuyPrice()));
        }
        
        // Check transactions table
        long transactionCount = transactionRepository.count();
        System.out.println("\nTransaction Records: " + transactionCount);
        
        if (transactionCount > 0) {
            System.out.println("Recent Transactions:");
            transactionRepository.findAllByOrderByTimestampDesc().stream()
                .limit(5)
                .forEach(transaction -> 
                    System.out.printf("  %s %s %.8f @ $%.2f (%s)%n", 
                        transaction.getType(), transaction.getSymbol(), 
                        transaction.getQuantity(), transaction.getPrice(), 
                        transaction.getTimestamp()));
        }
        
        System.out.println("=".repeat(50));
        System.out.println("Database verification complete!");
        System.out.println("=".repeat(50));
    }
}

