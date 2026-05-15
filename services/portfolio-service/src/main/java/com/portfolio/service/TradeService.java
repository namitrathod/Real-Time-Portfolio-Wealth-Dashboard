package com.portfolio.service;

import com.portfolio.dto.TradeRequestDTO;
import com.portfolio.kafka.TradeEventProducer;
import com.portfolio.model.Trade;
import com.portfolio.model.enums.TradeStatus;
import com.portfolio.repository.TradeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class TradeService {
    private final TradeRepository tradeRepository;
    private final TradeEventProducer tradeEventProducer;

    public TradeService(TradeRepository tradeRepository, TradeEventProducer tradeEventProducer) {
        this.tradeRepository = tradeRepository;
        this.tradeEventProducer = tradeEventProducer;
    }

    @Transactional
    public Trade submitTrade(TradeRequestDTO request) {
        Trade trade = new Trade();
        trade.setAccountId(request.getAccountId());
        trade.setTicker(request.getTicker().toUpperCase());
        trade.setSide(request.getSide().toUpperCase());
        trade.setQuantity(request.getQuantity());
        trade.setPrice(request.getPrice());
        trade.setStatus(TradeStatus.PENDING);
        trade = tradeRepository.save(trade);
        tradeEventProducer.publishTradeSubmitted(trade);
        return trade;
    }

    public List<Trade> getTradeHistory(UUID accountId) {
        return tradeRepository.findByAccountIdOrderBySubmittedAtDesc(accountId);
    }

    @Transactional
    public void markSettled(UUID tradeId) {
        Trade trade = tradeRepository.findById(tradeId)
                .orElseThrow(() -> new IllegalArgumentException("Trade not found"));
        trade.setStatus(TradeStatus.SETTLED);
        trade.setSettledAt(Instant.now());
        tradeRepository.save(trade);
    }

    @Transactional
    public void markFailed(UUID tradeId) {
        Trade trade = tradeRepository.findById(tradeId)
                .orElseThrow(() -> new IllegalArgumentException("Trade not found"));
        trade.setStatus(TradeStatus.FAILED);
        tradeRepository.save(trade);
    }
}
