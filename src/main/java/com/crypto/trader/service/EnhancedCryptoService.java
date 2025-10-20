package com.crypto.trader.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

@Service
public class EnhancedCryptoService {

    private static final Logger logger = LogManager.getLogger(EnhancedCryptoService.class);

    @Autowired
    private CryptoPriceService cryptoPriceService;

    private final WebClient coinGeckoClient;
    private final WebClient binanceClient;
    private final WebClient coinbaseClient;
    private final WebClient newsClient;

    public EnhancedCryptoService() {
        this.coinGeckoClient = WebClient.builder()
                .baseUrl("https://api.coingecko.com/api/v3")
                .build();
        this.binanceClient = WebClient.builder()
                .baseUrl("https://api.binance.com/api/v3")
                .build();
        this.coinbaseClient = WebClient.builder()
                .baseUrl("https://api.coinbase.com/v2")
                .build();
        this.newsClient = WebClient.builder()
                .baseUrl("https://min-api.cryptocompare.com/data/v2")
                .build();
    }

    public Map<String, BigDecimal> getPricesInCurrency(String targetCurrency) {
        try {
            String[] symbols = {"bitcoin", "ethereum", "binancecoin", "cardano", "solana"};

            Map<String, BigDecimal> prices = new HashMap<>();

            for (String symbol : symbols) {
                try {
                    Mono<Map> response = coinGeckoClient.get()
                            .uri("/simple/price?ids={symbol}&vs_currencies={currency}",
                                 symbol, targetCurrency.toLowerCase())
                            .retrieve()
                            .bodyToMono(Map.class);

                    Map<String, Object> result = response.block();

                    if (result != null && result.containsKey(symbol)) {
                        Map<String, Object> cryptoData = (Map<String, Object>) result.get(symbol);
                        BigDecimal price = new BigDecimal(cryptoData.get(targetCurrency.toLowerCase()).toString());
                        prices.put(symbol.toUpperCase(), price);
                    }

                    Thread.sleep(100); // Rate limiting
                } catch (Exception e) {
                    logger.error("Error fetching {} price in {}: {}", symbol, targetCurrency, e.getMessage());
                }
            }

            return prices;
        } catch (Exception e) {
            logger.error("Error in getPricesInCurrency: {}", e.getMessage());
            return new HashMap<>();
        }
    }

    public Map<String, Map<String, BigDecimal>> compareExchangePrices(String symbol) {
        Map<String, Map<String, BigDecimal>> exchangePrices = new HashMap<>();

        try {
            // CoinGecko price
            BigDecimal coinGeckoPrice = cryptoPriceService.getCurrentPrice(symbol);
            if (coinGeckoPrice.compareTo(BigDecimal.ZERO) > 0) {
                Map<String, BigDecimal> coinGeckoData = new HashMap<>();
                coinGeckoData.put("price", coinGeckoPrice);
                exchangePrices.put("COINGECKO", coinGeckoData);
            }

            // Binance price (simplified - in production would need proper API key and parsing)
            try {
                String binanceSymbol = symbol.equals("BTC") ? "BTCUSDT" :
                                     symbol.equals("ETH") ? "ETHUSDT" : symbol + "USDT";

                Mono<Map> binanceResponse = binanceClient.get()
                        .uri("/ticker/price?symbol={symbol}", binanceSymbol)
                        .retrieve()
                        .bodyToMono(Map.class);

                Map<String, Object> binanceResult = binanceResponse.block();
                if (binanceResult != null && binanceResult.containsKey("price")) {
                    BigDecimal binancePrice = new BigDecimal(binanceResult.get("price").toString());
                    Map<String, BigDecimal> binanceData = new HashMap<>();
                    binanceData.put("price", binancePrice);
                    exchangePrices.put("BINANCE", binanceData);
                }
            } catch (Exception e) {
                logger.warn("Could not fetch Binance price for {}: {}", symbol, e.getMessage());
            }

            // Coinbase price (simplified)
            try {
                String coinbaseId = symbol.toLowerCase();
                if (symbol.equals("BTC")) coinbaseId = "bitcoin";
                else if (symbol.equals("ETH")) coinbaseId = "ethereum";

                Mono<Map> coinbaseResponse = coinbaseClient.get()
                        .uri("/exchange-rates?currency={currency}", coinbaseId)
                        .retrieve()
                        .bodyToMono(Map.class);

                Map<String, Object> coinbaseResult = coinbaseResponse.block();
                if (coinbaseResult != null && coinbaseResult.containsKey("data")) {
                    Map<String, Object> data = (Map<String, Object>) coinbaseResult.get("data");
                    if (data.containsKey("rates") && ((Map) data.get("rates")).containsKey("USD")) {
                        Map<String, Object> rates = (Map<String, Object>) data.get("rates");
                        BigDecimal coinbasePrice = new BigDecimal(rates.get("USD").toString());
                        Map<String, BigDecimal> coinbaseData = new HashMap<>();
                        coinbaseData.put("price", coinbasePrice);
                        exchangePrices.put("COINBASE", coinbaseData);
                    }
                }
            } catch (Exception e) {
                logger.warn("Could not fetch Coinbase price for {}: {}", symbol, e.getMessage());
            }

            // Calculate price differences
            if (exchangePrices.size() > 1) {
                List<BigDecimal> prices = exchangePrices.values().stream()
                        .map(data -> data.get("price"))
                        .collect(Collectors.toList());

                BigDecimal minPrice = prices.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
                BigDecimal maxPrice = prices.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);

                for (Map<String, BigDecimal> exchangeData : exchangePrices.values()) {
                    BigDecimal price = exchangeData.get("price");
                    BigDecimal diffFromMin = price.subtract(minPrice);
                    BigDecimal diffPercent = minPrice.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO :
                        diffFromMin.divide(minPrice, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
                    exchangeData.put("diffFromMin", diffFromMin);
                    exchangeData.put("diffPercent", diffPercent);
                }
            }

            return exchangePrices;
        } catch (Exception e) {
            logger.error("Error comparing exchange prices for {}: {}", symbol, e.getMessage());
            return exchangePrices;
        }
    }

    public List<Map<String, Object>> getCryptoNews() {
        List<Map<String, Object>> news = new ArrayList<>();

        try {
            // Using CryptoCompare API for news (free tier)
            Mono<Map> response = newsClient.get()
                    .uri("/news/?lang=EN&api_key=demo") // In production, use real API key
                    .retrieve()
                    .bodyToMono(Map.class);

            Map<String, Object> result = response.block();

            if (result != null && result.containsKey("Data")) {
                List<Map<String, Object>> articles = (List<Map<String, Object>>) result.get("Data");

                for (int i = 0; i < Math.min(10, articles.size()); i++) {
                    Map<String, Object> article = articles.get(i);
                    Map<String, Object> newsItem = new HashMap<>();
                    newsItem.put("title", article.get("title"));
                    newsItem.put("url", article.get("url"));
                    newsItem.put("source", article.get("source"));
                    newsItem.put("published_on", article.get("published_on"));
                    news.add(newsItem);
                }
            }
        } catch (Exception e) {
            logger.error("Error fetching crypto news: {}", e.getMessage());
        }

        return news;
    }

    public Map<String, Object> getSentimentAnalysis(String symbol) {
        Map<String, Object> sentiment = new HashMap<>();

        try {
            // Simplified sentiment analysis - in production would use NLP APIs
            // For demo, we'll use price momentum as a proxy for sentiment

            BigDecimal priceChange24h = cryptoPriceService.getPriceChangePercent24h(symbol);
            BigDecimal priceChange7d = getPriceChangePercent(symbol, 7);

            String sentimentText;
            String indicator;

            if (priceChange24h.compareTo(BigDecimal.valueOf(5)) > 0 &&
                priceChange7d.compareTo(BigDecimal.valueOf(10)) > 0) {
                sentimentText = "VERY BULLISH";
                indicator = "🟢";
            } else if (priceChange24h.compareTo(BigDecimal.valueOf(2)) > 0 &&
                       priceChange7d.compareTo(BigDecimal.valueOf(5)) > 0) {
                sentimentText = "BULLISH";
                indicator = "🟡";
            } else if (priceChange24h.compareTo(BigDecimal.valueOf(-2)) < 0 &&
                       priceChange7d.compareTo(BigDecimal.valueOf(-5)) < 0) {
                sentimentText = "BEARISH";
                indicator = "🔴";
            } else if (priceChange24h.compareTo(BigDecimal.valueOf(-5)) < 0 &&
                       priceChange7d.compareTo(BigDecimal.valueOf(-10)) < 0) {
                sentimentText = "VERY BEARISH";
                indicator = "🔴🔴";
            } else {
                sentimentText = "NEUTRAL";
                indicator = "⚪";
            }

            sentiment.put("symbol", symbol);
            sentiment.put("sentiment", sentimentText);
            sentiment.put("indicator", indicator);
            sentiment.put("priceChange24h", priceChange24h);
            sentiment.put("priceChange7d", priceChange7d);

        } catch (Exception e) {
            logger.error("Error analyzing sentiment for {}: {}", symbol, e.getMessage());
            sentiment.put("symbol", symbol);
            sentiment.put("sentiment", "UNKNOWN");
            sentiment.put("indicator", "❓");
        }

        return sentiment;
    }

    private BigDecimal getPriceChangePercent(String symbol, int days) {
        try {
            // Simplified - would need historical data API in production
            // For demo, using 24h change as proxy
            return cryptoPriceService.getPriceChangePercent24h(symbol);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    public List<String> getSupportedCurrencies() {
        return Arrays.asList("USD", "EUR", "GBP", "JPY", "INR", "CAD", "AUD", "CHF", "CNY", "KRW");
    }
}