package com.settlement.saga;

import com.fasterxml.jackson.databind.JsonNode;
import com.settlement.model.SettlementRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TradeSaga {
    private static final Logger log = LoggerFactory.getLogger(TradeSaga.class);

    private final ReserveFundsStep reserveFundsStep;
    private final ConfirmWithExchangeStep confirmWithExchangeStep;
    private final CommitOrCompensateStep commitOrCompensateStep;

    public TradeSaga(ReserveFundsStep reserveFundsStep,
                     ConfirmWithExchangeStep confirmWithExchangeStep,
                     CommitOrCompensateStep commitOrCompensateStep) {
        this.reserveFundsStep = reserveFundsStep;
        this.confirmWithExchangeStep = confirmWithExchangeStep;
        this.commitOrCompensateStep = commitOrCompensateStep;
    }

    public void execute(JsonNode tradeEvent) {
        SettlementRecord record = null;
        try {
            record = reserveFundsStep.execute(tradeEvent);
            boolean confirmed = confirmWithExchangeStep.execute(record);
            if (confirmed) {
                commitOrCompensateStep.commit(record);
                log.info("Saga completed for trade {}", record.getTradeId());
            } else {
                commitOrCompensateStep.compensate(record, "Exchange confirmation failed");
                log.warn("Saga compensated for trade {}", record.getTradeId());
            }
        } catch (Exception e) {
            if (record != null) {
                commitOrCompensateStep.compensate(record, e.getMessage());
            }
            log.error("Saga error: {}", e.getMessage());
        }
    }
}
