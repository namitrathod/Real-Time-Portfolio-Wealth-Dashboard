package com.portfolio.service;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PriceCache {
    private static final Map<String, BigDecimal> DEFAULTS = Map.of(
            "AAPL", new BigDecimal("213.00"),
            "MSFT", new BigDecimal("420.00"),
            "GOOGL", new BigDecimal("175.00"),
            "JPM", new BigDecimal("198.00"),
            "GS", new BigDecimal("450.00")
    );

    private final Map<String, BigDecimal> prices = new ConcurrentHashMap<>(DEFAULTS);

    public BigDecimal getPrice(String ticker) {
        return prices.getOrDefault(ticker, BigDecimal.ZERO);
    }

    public void updatePrice(String ticker, BigDecimal price) {
        if (price != null && price.compareTo(BigDecimal.ZERO) > 0) {
            prices.put(ticker, price);
        }
    }

    public Map<String, BigDecimal> getAll() {
        return Map.copyOf(prices);
    }
}
