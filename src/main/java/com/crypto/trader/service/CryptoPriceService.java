package com.crypto.trader.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.crypto.trader.entity.CryptoMaster;
import com.crypto.trader.entity.PriceHistory;
import com.crypto.trader.repository.CryptoMasterRepository;
import com.crypto.trader.repository.PriceHistoryRepository;

import reactor.core.publisher.Mono;

@Service
public class CryptoPriceService {
    
    private static final Logger logger = LogManager.getLogger(CryptoPriceService.class);
    
    @Autowired
    private CryptoMasterRepository cryptoMasterRepository;

    @Autowired
    private PriceHistoryRepository priceHistoryRepository;

    private final WebClient webClient;
    
    public CryptoPriceService() {
        this.webClient = WebClient.builder()
                .baseUrl("https://api.coingecko.com/api/v3")
                .build();
    }
    
    public void fetchAndUpdatePrices() {
        try {
            logger.info("Starting to fetch crypto prices from CoinGecko API");
            
            // Fetch popular cryptocurrencies
            String[] symbols = {"bitcoin", "ethereum", "binancecoin", "cardano", "solana", "polkadot", "chainlink", "litecoin"};
            
            for (String symbol : symbols) {
                try {
                    fetchCryptoPrice(symbol);
                    Thread.sleep(100); // Rate limiting - be respectful to the API
                } catch (Exception e) {
                    logger.error("Error fetching price for {}: {}", symbol, e.getMessage());
                }
            }
            
            logger.info("Successfully updated crypto prices");
        } catch (Exception e) {
            logger.error("Error in fetchAndUpdatePrices: {}", e.getMessage());
        }
    }
    
    private void fetchCryptoPrice(String symbol) {
        try {
            Mono<Map> response = webClient.get()
                    .uri("/simple/price?ids={symbol}&vs_currencies=usd", symbol)
                    .retrieve()
                    .bodyToMono(Map.class);
            
            Map<String, Object> result = response.block();
            
            if (result != null && result.containsKey(symbol)) {
                Map<String, Object> cryptoData = (Map<String, Object>) result.get(symbol);
                BigDecimal price = new BigDecimal(cryptoData.get("usd").toString());
                
                Optional<CryptoMaster> existingCrypto = cryptoMasterRepository.findBySymbol(symbol.toUpperCase());
                
                if (existingCrypto.isPresent()) {
                    CryptoMaster crypto = existingCrypto.get();
                    crypto.setCurrentPrice(price);
                    crypto.setLastUpdated(LocalDateTime.now());
                    cryptoMasterRepository.save(crypto);
                    logger.debug("Updated price for {}: ${}", symbol.toUpperCase(), price);
                } else {
                    CryptoMaster newCrypto = new CryptoMaster(symbol.toUpperCase(), symbol, price);
                    cryptoMasterRepository.save(newCrypto);
                    logger.debug("Added new crypto {}: ${}", symbol.toUpperCase(), price);
                }

                // Store price history
                PriceHistory priceHistory = new PriceHistory(symbol.toUpperCase(), price);
                priceHistoryRepository.save(priceHistory);
            }
        } catch (Exception e) {
            logger.error("Error fetching price for {}: {}", symbol, e.getMessage());
        }
    }
    
    public Optional<CryptoMaster> getCryptoBySymbol(String symbol) {
        return cryptoMasterRepository.findBySymbol(symbol.toUpperCase());
    }
    
    public List<CryptoMaster> getAllCryptos() {
        return cryptoMasterRepository.findAll();
    }
    
    public BigDecimal getCurrentPrice(String symbol) {
        Optional<CryptoMaster> crypto = cryptoMasterRepository.findBySymbol(symbol.toUpperCase());
        return crypto.map(CryptoMaster::getCurrentPrice).orElse(BigDecimal.ZERO);
    }

    public List<PriceHistory> getPriceHistory(String symbol) {
        return priceHistoryRepository.findBySymbolOrderByTimestampDesc(symbol.toUpperCase());
    }

    public List<PriceHistory> getPriceHistorySince(String symbol, LocalDateTime since) {
        return priceHistoryRepository.findBySymbolSince(symbol.toUpperCase(), since);
    }

    public BigDecimal getPriceChange24h(String symbol) {
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        List<PriceHistory> history = getPriceHistorySince(symbol, yesterday);
        if (history.size() < 2) return BigDecimal.ZERO;

        BigDecimal currentPrice = getCurrentPrice(symbol);
        BigDecimal yesterdayPrice = history.get(history.size() - 1).getPrice();
        return currentPrice.subtract(yesterdayPrice);
    }

    public BigDecimal getPriceChangePercent24h(String symbol) {
        BigDecimal change = getPriceChange24h(symbol);
        BigDecimal currentPrice = getCurrentPrice(symbol);
        if (currentPrice.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return change.divide(currentPrice, 4, BigDecimal.ROUND_HALF_UP).multiply(BigDecimal.valueOf(100));
    }
}

