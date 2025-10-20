package com.crypto.trader.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import com.crypto.trader.service.CryptoPriceService;

@Component
public class LivePriceFetcher implements CommandLineRunner {
    
    @Autowired
    private CryptoPriceService cryptoPriceService;
    
    @Override
    public void run(String... args) throws Exception {
        // Only run if --fetch-prices argument is passed
        if (args.length > 0 && "--fetch-prices".equals(args[0])) {
            fetchLivePrices();
        }
    }
    
    private void fetchLivePrices() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("           FETCHING LIVE CRYPTO PRICES");
        System.out.println("=".repeat(60));
        
        try {
            System.out.println("🔄 Fetching latest prices from CoinGecko API...");
            cryptoPriceService.fetchAndUpdatePrices();
            
            System.out.println("\n✅ Successfully updated live prices!");
            System.out.println("\n📊 Current Live Crypto Prices:");
            System.out.printf("%-12s %-20s %-15s %-20s%n", "Symbol", "Name", "Price (USD)", "Last Updated");
            System.out.println("-".repeat(70));
            
            cryptoPriceService.getAllCryptos().forEach(crypto -> 
                System.out.printf("%-12s %-20s $%-14.2f %-20s%n", 
                    crypto.getSymbol(), crypto.getName(), crypto.getCurrentPrice(), 
                    crypto.getLastUpdated().toString().substring(11, 19)));
                    
            System.out.println("\n" + "=".repeat(60));
            System.out.println("Live price fetch completed!");
            System.out.println("=".repeat(60));
            
        } catch (Exception e) {
            System.out.println("❌ Error fetching live prices: " + e.getMessage());
        }
    }
}

