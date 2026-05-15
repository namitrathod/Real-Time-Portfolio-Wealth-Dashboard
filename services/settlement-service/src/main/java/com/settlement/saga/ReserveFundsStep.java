package com.settlement.saga;

import com.fasterxml.jackson.databind.JsonNode;
import com.settlement.model.Account;
import com.settlement.model.Holding;
import com.settlement.model.SettlementRecord;
import com.settlement.model.enums.SettlementStatus;
import com.settlement.repository.AccountRepository;
import com.settlement.repository.HoldingRepository;
import com.settlement.repository.SettlementRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Component
public class ReserveFundsStep {
    private final AccountRepository accountRepository;
    private final HoldingRepository holdingRepository;
    private final SettlementRepository settlementRepository;

    public ReserveFundsStep(AccountRepository accountRepository,
                            HoldingRepository holdingRepository,
                            SettlementRepository settlementRepository) {
        this.accountRepository = accountRepository;
        this.holdingRepository = holdingRepository;
        this.settlementRepository = settlementRepository;
    }

    @Transactional
    public SettlementRecord execute(JsonNode tradeEvent) {
        UUID tradeId = UUID.fromString(tradeEvent.get("tradeId").asText());
        UUID accountId = UUID.fromString(tradeEvent.get("accountId").asText());
        String side = tradeEvent.get("side").asText();
        BigDecimal quantity = tradeEvent.get("quantity").decimalValue();
        BigDecimal price = tradeEvent.get("requestedPrice").decimalValue();
        BigDecimal amount = price.multiply(quantity);

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalStateException("Account not found"));

        if ("BUY".equals(side)) {
            if (account.getCashBalance().compareTo(amount) < 0) {
                throw new IllegalStateException("Insufficient funds");
            }
            account.setCashBalance(account.getCashBalance().subtract(amount));
            account.setReservedCash(account.getReservedCash().add(amount));
            accountRepository.save(account);
        } else {
            Holding holding = holdingRepository.findByAccountIdAndTicker(accountId, tradeEvent.get("ticker").asText())
                    .orElseThrow(() -> new IllegalStateException("No holding to sell"));
            if (holding.getQuantity().compareTo(quantity) < 0) {
                throw new IllegalStateException("Insufficient shares");
            }
        }

        SettlementRecord record = new SettlementRecord();
        record.setTradeId(tradeId);
        record.setAccountId(accountId);
        record.setTicker(tradeEvent.get("ticker").asText());
        record.setSide(side);
        record.setQuantity(quantity);
        record.setPrice(price);
        record.setReservedAmount("BUY".equals(side) ? amount : BigDecimal.ZERO);
        record.setStatus(SettlementStatus.RESERVED);
        record.setUpdatedAt(Instant.now());
        return settlementRepository.save(record);
    }
}
