package com.settlement.saga;

import com.settlement.kafka.SettlementEventProducer;
import com.settlement.model.SettlementRecord;
import com.settlement.model.enums.SettlementStatus;
import com.settlement.repository.AccountRepository;
import com.settlement.repository.SettlementRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Component
public class CommitOrCompensateStep {
    private final SettlementRepository settlementRepository;
    private final AccountRepository accountRepository;
    private final SettlementEventProducer eventProducer;

    public CommitOrCompensateStep(SettlementRepository settlementRepository,
                                  AccountRepository accountRepository,
                                  SettlementEventProducer eventProducer) {
        this.settlementRepository = settlementRepository;
        this.accountRepository = accountRepository;
        this.eventProducer = eventProducer;
    }

    @Transactional
    public void commit(SettlementRecord record) {
        record.setStatus(SettlementStatus.CONFIRMED);
        record.setUpdatedAt(Instant.now());
        settlementRepository.save(record);

        Map<String, Object> event = buildEvent(record);
        eventProducer.publishConfirmed(event);
        eventProducer.publishAudit(auditEvent("TRADE_CONFIRMED", record));
    }

    @Transactional
    public void compensate(SettlementRecord record, String reason) {
        if (record.getReservedAmount() != null && record.getReservedAmount().signum() > 0) {
            accountRepository.findById(record.getAccountId()).ifPresent(account -> {
                account.setCashBalance(account.getCashBalance().add(record.getReservedAmount()));
                account.setReservedCash(account.getReservedCash().subtract(record.getReservedAmount()));
                accountRepository.save(account);
            });
        }
        record.setStatus(SettlementStatus.COMPENSATED);
        record.setUpdatedAt(Instant.now());
        settlementRepository.save(record);

        Map<String, Object> event = buildEvent(record);
        event.put("reason", reason);
        event.put("reservedAmount", record.getReservedAmount());
        eventProducer.publishFailed(event);
        eventProducer.publishAudit(auditEvent("TRADE_FAILED", record));
    }

    private Map<String, Object> buildEvent(SettlementRecord record) {
        Map<String, Object> event = new HashMap<>();
        event.put("tradeId", record.getTradeId().toString());
        event.put("accountId", record.getAccountId().toString());
        event.put("ticker", record.getTicker());
        event.put("side", record.getSide());
        event.put("quantity", record.getQuantity());
        event.put("price", record.getPrice());
        return event;
    }

    private Map<String, Object> auditEvent(String type, SettlementRecord record) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", type);
        event.put("tradeId", record.getTradeId().toString());
        event.put("accountId", record.getAccountId().toString());
        event.put("service", "settlement-service");
        event.put("timestamp", Instant.now().toString());
        event.put("details", Map.of("ticker", record.getTicker(), "side", record.getSide()));
        return event;
    }
}
