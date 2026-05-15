package com.settlement.saga;

import com.settlement.model.SettlementRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.Random;

@Component
public class ConfirmWithExchangeStep {
    private final double failureRate;
    private final Random random = new Random();

    public ConfirmWithExchangeStep(@Value("${settlement.failure-rate:0.05}") double failureRate) {
        this.failureRate = failureRate;
    }

    public boolean execute(SettlementRecord record) {
        // Simulate exchange confirmation with occasional failure
        return random.nextDouble() >= failureRate;
    }
}
