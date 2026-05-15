package com.portfolio.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class PortfolioSummaryDTO {
    private UUID accountId;
    private String accountName;
    private BigDecimal cashBalance;
    private BigDecimal holdingsValue;
    private BigDecimal totalValue;
    private BigDecimal totalCost;
    private BigDecimal totalPnl;
    private BigDecimal totalPnlPct;
    private List<HoldingDTO> holdings;

    public UUID getAccountId() { return accountId; }
    public void setAccountId(UUID accountId) { this.accountId = accountId; }
    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }
    public BigDecimal getCashBalance() { return cashBalance; }
    public void setCashBalance(BigDecimal cashBalance) { this.cashBalance = cashBalance; }
    public BigDecimal getHoldingsValue() { return holdingsValue; }
    public void setHoldingsValue(BigDecimal holdingsValue) { this.holdingsValue = holdingsValue; }
    public BigDecimal getTotalValue() { return totalValue; }
    public void setTotalValue(BigDecimal totalValue) { this.totalValue = totalValue; }
    public BigDecimal getTotalCost() { return totalCost; }
    public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }
    public BigDecimal getTotalPnl() { return totalPnl; }
    public void setTotalPnl(BigDecimal totalPnl) { this.totalPnl = totalPnl; }
    public BigDecimal getTotalPnlPct() { return totalPnlPct; }
    public void setTotalPnlPct(BigDecimal totalPnlPct) { this.totalPnlPct = totalPnlPct; }
    public List<HoldingDTO> getHoldings() { return holdings; }
    public void setHoldings(List<HoldingDTO> holdings) { this.holdings = holdings; }
}
