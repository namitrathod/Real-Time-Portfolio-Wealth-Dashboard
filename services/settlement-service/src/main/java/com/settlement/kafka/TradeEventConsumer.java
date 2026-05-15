package com.settlement.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.settlement.saga.TradeSaga;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TradeEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(TradeEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final TradeSaga tradeSaga;

    public TradeEventConsumer(ObjectMapper objectMapper, TradeSaga tradeSaga) {
        this.objectMapper = objectMapper;
        this.tradeSaga = tradeSaga;
    }

    @KafkaListener(topics = "trade.submitted", groupId = "settlement-service")
    public void onTradeSubmitted(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            log.info("Processing trade settlement for {}", node.get("tradeId").asText());
            tradeSaga.execute(node);
        } catch (Exception e) {
            log.error("Settlement failed: {}", e.getMessage());
        }
    }
}
