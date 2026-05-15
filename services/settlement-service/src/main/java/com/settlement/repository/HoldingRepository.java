package com.settlement.repository;

import com.settlement.model.Holding;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface HoldingRepository extends JpaRepository<Holding, UUID> {
    Optional<Holding> findByAccountIdAndTicker(UUID accountId, String ticker);
}
