package com.portfolio.service;

import com.portfolio.dto.PnlHistoryDTO;
import com.portfolio.model.Account;
import com.portfolio.repository.AccountRepository;
import com.portfolio.repository.PnlSnapshotRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final PnlSnapshotRepository pnlSnapshotRepository;

    public AccountService(AccountRepository accountRepository, PnlSnapshotRepository pnlSnapshotRepository) {
        this.accountRepository = accountRepository;
        this.pnlSnapshotRepository = pnlSnapshotRepository;
    }

    public Account getAccount(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + id));
    }

    public List<PnlHistoryDTO> getPnlHistory(UUID accountId) {
        return pnlSnapshotRepository.findByAccountIdOrderBySnapshotDateAsc(accountId).stream()
                .map(s -> new PnlHistoryDTO(s.getSnapshotDate(), s.getTotalValue(), s.getTotalPnl()))
                .toList();
    }
}
