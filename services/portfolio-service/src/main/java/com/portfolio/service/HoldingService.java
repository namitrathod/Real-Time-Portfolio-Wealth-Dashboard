package com.portfolio.service;

import com.portfolio.model.Holding;
import com.portfolio.repository.HoldingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import java.util.UUID;

@Service
public class HoldingService {
    private final HoldingRepository holdingRepository;

    public HoldingService(HoldingRepository holdingRepository) {
        this.holdingRepository = holdingRepository;
    }

    @Transactional
    public void applyBuy(UUID accountId, String ticker, BigDecimal quantity, BigDecimal price) {
        Optional<Holding> existing = holdingRepository.findByAccountIdAndTicker(accountId, ticker);
        if (existing.isPresent()) {
            Holding h = existing.get();
            BigDecimal totalQty = h.getQuantity().add(quantity);
            BigDecimal totalCost = h.getAvgCost().multiply(h.getQuantity()).add(price.multiply(quantity));
            h.setQuantity(totalQty);
            h.setAvgCost(totalCost.divide(totalQty, 4, RoundingMode.HALF_UP));
            holdingRepository.save(h);
        } else {
            Holding h = new Holding();
            h.setAccountId(accountId);
            h.setTicker(ticker);
            h.setQuantity(quantity);
            h.setAvgCost(price);
            holdingRepository.save(h);
        }
    }

    @Transactional
    public void applySell(UUID accountId, String ticker, BigDecimal quantity) {
        Holding h = holdingRepository.findByAccountIdAndTicker(accountId, ticker)
                .orElseThrow(() -> new IllegalStateException("No holding for " + ticker));
        if (h.getQuantity().compareTo(quantity) < 0) {
            throw new IllegalStateException("Insufficient shares");
        }
        BigDecimal remaining = h.getQuantity().subtract(quantity);
        if (remaining.compareTo(BigDecimal.ZERO) == 0) {
            holdingRepository.delete(h);
        } else {
            h.setQuantity(remaining);
            holdingRepository.save(h);
        }
    }
}
