package com.portfolio.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.model.Trade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class TradeEventProducer {
    private static final Logger log = LoggerFactory.getLogger(TradeEventProducer.class);
    private static final String TOPIC = "trade.submitted";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public TradeEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishTradeSubmitted(Trade trade) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("tradeId", trade.getId().toString());
            event.put("accountId", trade.getAccountId().toString());
            event.put("ticker", trade.getTicker());
            event.put("side", trade.getSide());
            event.put("quantity", trade.getQuantity());
            event.put("requestedPrice", trade.getPrice());
            event.put("submittedAt", trade.getSubmittedAt().toString());
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(TOPIC, trade.getId().toString(), payload);
            log.info("Published trade.submitted for {}", trade.getId());
        } catch (Exception e) {
            throw new RuntimeException("Failed to publish trade event", e);
        }
    }
}
