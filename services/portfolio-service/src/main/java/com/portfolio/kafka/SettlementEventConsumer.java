package com.portfolio.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.service.SettlementHandler;
import com.portfolio.service.TradeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.UUID;

@Component
public class SettlementEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(SettlementEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final SettlementHandler settlementHandler;
    private final TradeService tradeService;

    public SettlementEventConsumer(ObjectMapper objectMapper,
                                   SettlementHandler settlementHandler,
                                   TradeService tradeService) {
        this.objectMapper = objectMapper;
        this.settlementHandler = settlementHandler;
        this.tradeService = tradeService;
    }

    @KafkaListener(topics = "trade.confirmed", groupId = "portfolio-service")
    public void onTradeConfirmed(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            UUID tradeId = UUID.fromString(node.get("tradeId").asText());
            UUID accountId = UUID.fromString(node.get("accountId").asText());
            String ticker = node.get("ticker").asText();
            String side = node.get("side").asText();
            BigDecimal quantity = node.get("quantity").decimalValue();
            BigDecimal price = node.get("price").decimalValue();
            settlementHandler.commitTrade(tradeId, accountId, ticker, side, quantity, price);
            log.info("Trade {} settled", tradeId);
        } catch (Exception e) {
            log.error("Failed to process trade.confirmed: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "trade.failed", groupId = "portfolio-service")
    public void onTradeFailed(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            UUID tradeId = UUID.fromString(node.get("tradeId").asText());
            tradeService.markFailed(tradeId);
            log.info("Trade {} marked failed (funds released by settlement saga)", tradeId);
        } catch (Exception e) {
            log.error("Failed to process trade.failed: {}", e.getMessage());
        }
    }
}
