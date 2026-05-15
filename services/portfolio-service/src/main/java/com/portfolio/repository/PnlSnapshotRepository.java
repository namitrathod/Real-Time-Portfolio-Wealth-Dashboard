package com.portfolio.repository;

import com.portfolio.model.PnlSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface PnlSnapshotRepository extends JpaRepository<PnlSnapshot, UUID> {
    List<PnlSnapshot> findByAccountIdOrderBySnapshotDateAsc(UUID accountId);
}
