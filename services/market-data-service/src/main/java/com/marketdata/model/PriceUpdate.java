package com.marketdata.model;

import java.time.Instant;

public class PriceUpdate {
    private String ticker;
    private double price;
    private double change;
    private double changePct;
    private String timestamp;

    public PriceUpdate() {}

    public PriceUpdate(String ticker, double price, double change, double changePct) {
        this.ticker = ticker;
        this.price = price;
        this.change = change;
        this.changePct = changePct;
        this.timestamp = Instant.now().toString();
    }

    public String getTicker() { return ticker; }
    public void setTicker(String ticker) { this.ticker = ticker; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public double getChange() { return change; }
    public void setChange(double change) { this.change = change; }
    public double getChangePct() { return changePct; }
    public void setChangePct(double changePct) { this.changePct = changePct; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}
