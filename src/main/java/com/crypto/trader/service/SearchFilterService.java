package com.crypto.trader.service;

import com.crypto.trader.entity.CryptoMaster;
import com.crypto.trader.repository.CryptoMasterRepository;
import com.crypto.trader.repository.WatchlistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SearchFilterService {

    @Autowired
    private CryptoMasterRepository cryptoMasterRepository;

    @Autowired
    private WatchlistRepository watchlistRepository;

    @Autowired
    private CryptoPriceService cryptoPriceService;

    public List<CryptoMaster> searchCryptos(String query) {
        return cryptoMasterRepository.findAll().stream()
                .filter(crypto -> crypto.getSymbol().toLowerCase().contains(query.toLowerCase()) ||
                                 crypto.getName().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<CryptoMaster> filterByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return cryptoMasterRepository.findAll().stream()
                .filter(crypto -> {
                    BigDecimal price = crypto.getCurrentPrice();
                    return price.compareTo(minPrice) >= 0 && price.compareTo(maxPrice) <= 0;
                })
                .collect(Collectors.toList());
    }

    public List<CryptoMaster> getWatchlistCryptos() {
        return watchlistRepository.findAll().stream()
                .map(watchlist -> cryptoMasterRepository.findBySymbol(watchlist.getSymbol()))
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .collect(Collectors.toList());
    }

    public boolean addToWatchlist(String symbol) {
        if (watchlistRepository.existsBySymbol(symbol.toUpperCase())) {
            return false; // Already in watchlist
        }

        if (cryptoMasterRepository.findBySymbol(symbol.toUpperCase()).isPresent()) {
            watchlistRepository.save(new com.crypto.trader.entity.Watchlist(symbol.toUpperCase()));
            return true;
        }

        return false;
    }

    public boolean removeFromWatchlist(String symbol) {
        var watchlistOpt = watchlistRepository.findBySymbol(symbol.toUpperCase());
        if (watchlistOpt.isPresent()) {
            watchlistRepository.delete(watchlistOpt.get());
            return true;
        }
        return false;
    }

    public List<CryptoMaster> getPaginatedCryptos(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                   Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<CryptoMaster> cryptoPage = cryptoMasterRepository.findAll(pageable);
        return cryptoPage.getContent();
    }

    public List<CryptoMaster> sortCryptos(String sortBy, String sortDir) {
        List<CryptoMaster> cryptos = cryptoMasterRepository.findAll();

        return cryptos.stream()
                .sorted((c1, c2) -> {
                    int result = 0;
                    switch (sortBy.toLowerCase()) {
                        case "symbol":
                            result = c1.getSymbol().compareTo(c2.getSymbol());
                            break;
                        case "name":
                            result = c1.getName().compareTo(c2.getName());
                            break;
                        case "price":
                            result = c1.getCurrentPrice().compareTo(c2.getCurrentPrice());
                            break;
                        default:
                            result = c1.getSymbol().compareTo(c2.getSymbol());
                    }
                    return sortDir.equalsIgnoreCase("desc") ? -result : result;
                })
                .collect(Collectors.toList());
    }

    public List<CryptoMaster> getTopGainers(int limit) {
        return cryptoMasterRepository.findAll().stream()
                .sorted((c1, c2) -> cryptoPriceService.getPriceChangePercent24h(c2.getSymbol())
                        .compareTo(cryptoPriceService.getPriceChangePercent24h(c1.getSymbol())))
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<CryptoMaster> getTopLosers(int limit) {
        return cryptoMasterRepository.findAll().stream()
                .sorted((c1, c2) -> cryptoPriceService.getPriceChangePercent24h(c1.getSymbol())
                        .compareTo(cryptoPriceService.getPriceChangePercent24h(c2.getSymbol())))
                .limit(limit)
                .collect(Collectors.toList());
    }
}