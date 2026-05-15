package com.portfolio.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public class TradeRequestDTO {
    @NotNull
    private UUID accountId;
    @NotBlank
    private String ticker;
    @NotBlank
    @Pattern(regexp = "BUY|SELL")
    private String side;
    @NotNull
    @DecimalMin("0.000001")
    private BigDecimal quantity;
    @NotNull
    @DecimalMin("0.01")
    private BigDecimal price;

    public UUID getAccountId() { return accountId; }
    public void setAccountId(UUID accountId) { this.accountId = accountId; }
    public String getTicker() { return ticker; }
    public void setTicker(String ticker) { this.ticker = ticker; }
    public String getSide() { return side; }
    public void setSide(String side) { this.side = side; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
}
