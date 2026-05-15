package com.portfolio.repository;

import com.portfolio.model.Holding;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HoldingRepository extends JpaRepository<Holding, UUID> {
    List<Holding> findByAccountId(UUID accountId);
    Optional<Holding> findByAccountIdAndTicker(UUID accountId, String ticker);
}
