package com.audit.kafka;

import com.audit.model.AuditLog;
import com.audit.repository.AuditRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Component
public class AuditEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(AuditEventConsumer.class);

    private final ObjectMapper objectMapper;
    private final AuditRepository auditRepository;

    public AuditEventConsumer(ObjectMapper objectMapper, AuditRepository auditRepository) {
        this.objectMapper = objectMapper;
        this.auditRepository = auditRepository;
    }

    @KafkaListener(topics = "audit.events", groupId = "audit-service")
    public void onAuditEvent(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            AuditLog logEntry = new AuditLog();
            logEntry.setEventType(textOrDefault(node, "eventType", "UNKNOWN"));
            logEntry.setTradeId(textOrNull(node, "tradeId"));
            logEntry.setAccountId(textOrNull(node, "accountId"));
            logEntry.setService(textOrDefault(node, "service", "unknown"));
            logEntry.setTimestamp(Instant.parse(textOrDefault(node, "timestamp", Instant.now().toString())));
            if (node.has("details")) {
                logEntry.setDetails(jsonToMap(node.get("details")));
            }
            auditRepository.save(logEntry);
            log.debug("Audit logged: {}", logEntry.getEventType());
        } catch (Exception e) {
            log.warn("Failed to persist audit event: {}", e.getMessage());
        }
    }

    private String textOrDefault(JsonNode node, String field, String defaultVal) {
        return node.has(field) ? node.get(field).asText() : defaultVal;
    }

    private String textOrNull(JsonNode node, String field) {
        return node.has(field) && !node.get(field).isNull() ? node.get(field).asText() : null;
    }

    private Map<String, Object> jsonToMap(JsonNode node) {
        Map<String, Object> map = new HashMap<>();
        Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();
            map.put(entry.getKey(), entry.getValue().isTextual() ? entry.getValue().asText() : entry.getValue().toString());
        }
        return map;
    }
}
