package com.portfolio.service;

import com.portfolio.dto.HoldingDTO;
import com.portfolio.dto.PortfolioSummaryDTO;
import com.portfolio.model.Account;
import com.portfolio.model.Holding;
import com.portfolio.repository.AccountRepository;
import com.portfolio.repository.HoldingRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
public class PortfolioValuationService {
    private final AccountRepository accountRepository;
    private final HoldingRepository holdingRepository;
    private final PriceCache priceCache;

    public PortfolioValuationService(AccountRepository accountRepository,
                                     HoldingRepository holdingRepository,
                                     PriceCache priceCache) {
        this.accountRepository = accountRepository;
        this.holdingRepository = holdingRepository;
        this.priceCache = priceCache;
    }

    public PortfolioSummaryDTO getSummary(UUID accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId));
        List<HoldingDTO> holdings = getHoldings(accountId);
        BigDecimal holdingsValue = holdings.stream()
                .map(HoldingDTO::getMarketValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCost = holdings.stream()
                .map(h -> h.getAvgCost().multiply(h.getQuantity()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPnl = holdings.stream()
                .map(HoldingDTO::getUnrealizedPnl)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalValue = account.getCashBalance().add(holdingsValue);
        BigDecimal totalPnlPct = totalCost.compareTo(BigDecimal.ZERO) > 0
                ? totalPnl.divide(totalCost, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        PortfolioSummaryDTO summary = new PortfolioSummaryDTO();
        summary.setAccountId(accountId);
        summary.setAccountName(account.getName());
        summary.setCashBalance(account.getCashBalance());
        summary.setHoldingsValue(holdingsValue);
        summary.setTotalValue(totalValue);
        summary.setTotalCost(totalCost);
        summary.setTotalPnl(totalPnl);
        summary.setTotalPnlPct(totalPnlPct);
        summary.setHoldings(holdings);
        return summary;
    }

    public List<HoldingDTO> getHoldings(UUID accountId) {
        return holdingRepository.findByAccountId(accountId).stream()
                .map(this::toHoldingDTO)
                .toList();
    }

    private HoldingDTO toHoldingDTO(Holding holding) {
        BigDecimal currentPrice = priceCache.getPrice(holding.getTicker());
        BigDecimal marketValue = currentPrice.multiply(holding.getQuantity());
        BigDecimal costBasis = holding.getAvgCost().multiply(holding.getQuantity());
        BigDecimal unrealizedPnl = marketValue.subtract(costBasis);
        BigDecimal unrealizedPnlPct = costBasis.compareTo(BigDecimal.ZERO) > 0
                ? unrealizedPnl.divide(costBasis, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        HoldingDTO dto = new HoldingDTO();
        dto.setId(holding.getId());
        dto.setTicker(holding.getTicker());
        dto.setQuantity(holding.getQuantity());
        dto.setAvgCost(holding.getAvgCost());
        dto.setCurrentPrice(currentPrice);
        dto.setMarketValue(marketValue.setScale(2, RoundingMode.HALF_UP));
        dto.setUnrealizedPnl(unrealizedPnl.setScale(2, RoundingMode.HALF_UP));
        dto.setUnrealizedPnlPct(unrealizedPnlPct.setScale(2, RoundingMode.HALF_UP));
        return dto;
    }
}
