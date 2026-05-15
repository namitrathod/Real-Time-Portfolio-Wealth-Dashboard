package com.portfolio.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.service.PriceCache;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class PriceUpdateConsumer {
    private static final Logger log = LoggerFactory.getLogger(PriceUpdateConsumer.class);

    private final ObjectMapper objectMapper;
    private final PriceCache priceCache;

    public PriceUpdateConsumer(ObjectMapper objectMapper, PriceCache priceCache) {
        this.objectMapper = objectMapper;
        this.priceCache = priceCache;
    }

    @KafkaListener(topics = "price.updates", groupId = "portfolio-service")
    public void onPriceUpdate(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            String ticker = node.get("ticker").asText();
            BigDecimal price = node.get("price").decimalValue();
            priceCache.updatePrice(ticker, price);
        } catch (Exception e) {
            log.warn("Failed to process price update: {}", e.getMessage());
        }
    }
}
