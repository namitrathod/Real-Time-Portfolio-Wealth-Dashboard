package com.settlement.repository;

import com.settlement.model.SettlementRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface SettlementRepository extends JpaRepository<SettlementRecord, UUID> {
    Optional<SettlementRecord> findByTradeId(UUID tradeId);
}
