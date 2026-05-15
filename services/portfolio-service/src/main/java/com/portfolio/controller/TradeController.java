package com.portfolio.controller;

import com.portfolio.dto.TradeRequestDTO;
import com.portfolio.model.Trade;
import com.portfolio.service.TradeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/trades")
public class TradeController {
    private final TradeService tradeService;

    public TradeController(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    @PostMapping
    public ResponseEntity<Trade> submitTrade(@Valid @RequestBody TradeRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tradeService.submitTrade(request));
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<List<Trade>> getTradeHistory(@PathVariable UUID accountId) {
        return ResponseEntity.ok(tradeService.getTradeHistory(accountId));
    }
}
