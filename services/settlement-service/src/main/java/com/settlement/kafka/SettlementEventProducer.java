package com.settlement.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class SettlementEventProducer {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public SettlementEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishConfirmed(Map<String, Object> event) {
        send("trade.confirmed", event);
    }

    public void publishFailed(Map<String, Object> event) {
        send("trade.failed", event);
    }

    public void publishAudit(Map<String, Object> event) {
        send("audit.events", event);
    }

    private void send(String topic, Map<String, Object> event) {
        try {
            String key = event.getOrDefault("tradeId", "unknown").toString();
            kafkaTemplate.send(topic, key, objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            throw new RuntimeException("Failed to publish to " + topic, e);
        }
    }
}
