package com.portfolio.service;

import com.portfolio.model.Account;
import com.portfolio.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.UUID;

@Service
public class SettlementHandler {
    private final AccountRepository accountRepository;
    private final HoldingService holdingService;
    private final TradeService tradeService;

    public SettlementHandler(AccountRepository accountRepository,
                             HoldingService holdingService,
                             TradeService tradeService) {
        this.accountRepository = accountRepository;
        this.holdingService = holdingService;
        this.tradeService = tradeService;
    }

    @Transactional
    public void commitTrade(UUID tradeId, UUID accountId, String ticker, String side,
                            BigDecimal quantity, BigDecimal price) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        BigDecimal amount = price.multiply(quantity);

        if ("BUY".equals(side)) {
            // Cash was moved to reserved during settlement reserve step
            account.setReservedCash(account.getReservedCash().subtract(amount));
            holdingService.applyBuy(accountId, ticker, quantity, price);
        } else {
            account.setCashBalance(account.getCashBalance().add(amount));
            holdingService.applySell(accountId, ticker, quantity);
        }
        accountRepository.save(account);
        tradeService.markSettled(tradeId);
    }

    @Transactional
    public void releaseReservedFunds(UUID accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        account.setReservedCash(account.getReservedCash().subtract(amount));
        accountRepository.save(account);
    }
}
