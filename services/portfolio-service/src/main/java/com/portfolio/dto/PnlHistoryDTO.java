package com.portfolio.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PnlHistoryDTO {
    private LocalDate date;
    private BigDecimal totalValue;
    private BigDecimal totalPnl;

    public PnlHistoryDTO() {}
    public PnlHistoryDTO(LocalDate date, BigDecimal totalValue, BigDecimal totalPnl) {
        this.date = date;
        this.totalValue = totalValue;
        this.totalPnl = totalPnl;
    }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public BigDecimal getTotalValue() { return totalValue; }
    public void setTotalValue(BigDecimal totalValue) { this.totalValue = totalValue; }
    public BigDecimal getTotalPnl() { return totalPnl; }
    public void setTotalPnl(BigDecimal totalPnl) { this.totalPnl = totalPnl; }
}
