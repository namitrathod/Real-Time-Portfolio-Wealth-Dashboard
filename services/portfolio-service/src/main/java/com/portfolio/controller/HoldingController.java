package com.portfolio.controller;

import com.portfolio.dto.HoldingDTO;
import com.portfolio.service.PortfolioValuationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
public class HoldingController {
    private final PortfolioValuationService valuationService;

    public HoldingController(PortfolioValuationService valuationService) {
        this.valuationService = valuationService;
    }

    @GetMapping("/{id}/holdings")
    public ResponseEntity<List<HoldingDTO>> getHoldings(@PathVariable UUID id) {
        return ResponseEntity.ok(valuationService.getHoldings(id));
    }
}
