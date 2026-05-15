package com.marketdata.verticle;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marketdata.model.PriceUpdate;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.json.JsonObject;
import io.vertx.kafka.client.producer.KafkaProducer;
import io.vertx.kafka.client.producer.KafkaProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public class PriceFeedVerticle extends AbstractVerticle {
    private static final Logger log = LoggerFactory.getLogger(PriceFeedVerticle.class);
    private static final List<String> TICKERS = List.of("AAPL", "MSFT", "GOOGL", "JPM", "GS");
    private static final Map<String, Double> BASE_PRICES = Map.of(
            "AAPL", 213.0, "MSFT", 420.0, "GOOGL", 175.0, "JPM", 198.0, "GS", 450.0
    );

    private final String kafkaBootstrap;
    private final Map<String, Double> currentPrices = new ConcurrentHashMap<>(BASE_PRICES);
    private final Random random = new Random();
    private final ObjectMapper mapper = new ObjectMapper();
    private KafkaProducer<String, String> producer;

    public PriceFeedVerticle(String kafkaBootstrap) {
        this.kafkaBootstrap = kafkaBootstrap;
    }

    @Override
    public void start() {
        Map<String, String> config = new HashMap<>();
        config.put("bootstrap.servers", kafkaBootstrap);
        config.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        config.put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        config.put("acks", "1");

        producer = KafkaProducer.create(vertx, config);

        vertx.setPeriodic(1000, id -> TICKERS.forEach(this::emitPriceTick));
        log.info("Price feed started for tickers: {}", TICKERS);
    }

    private void emitPriceTick(String ticker) {
        double prev = currentPrices.get(ticker);
        double delta = (random.nextDouble() - 0.5) * prev * 0.004;
        double price = Math.round((prev + delta) * 100.0) / 100.0;
        double change = Math.round((price - BASE_PRICES.get(ticker)) * 100.0) / 100.0;
        double changePct = Math.round((change / BASE_PRICES.get(ticker)) * 10000.0) / 100.0;
        currentPrices.put(ticker, price);

        PriceUpdate update = new PriceUpdate(ticker, price, change, changePct);
        try {
            String json = mapper.writeValueAsString(update);
            vertx.eventBus().publish("price.feed", new JsonObject(json));
            producer.send(KafkaProducerRecord.create("price.updates", ticker, json));
        } catch (Exception e) {
            log.warn("Failed to emit price for {}: {}", ticker, e.getMessage());
        }
    }

    @Override
    public void stop() {
        if (producer != null) producer.close();
    }
}
