package com.portfolio.controller;

import com.portfolio.dto.PnlHistoryDTO;
import com.portfolio.dto.PortfolioSummaryDTO;
import com.portfolio.service.AccountService;
import com.portfolio.service.PortfolioValuationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService accountService;
    private final PortfolioValuationService valuationService;

    public AccountController(AccountService accountService, PortfolioValuationService valuationService) {
        this.accountService = accountService;
        this.valuationService = valuationService;
    }

    @GetMapping("/{id}/summary")
    public ResponseEntity<PortfolioSummaryDTO> getSummary(@PathVariable UUID id) {
        return ResponseEntity.ok(valuationService.getSummary(id));
    }

    @GetMapping("/{id}/pnl/history")
    public ResponseEntity<List<PnlHistoryDTO>> getPnlHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(accountService.getPnlHistory(id));
    }
}
