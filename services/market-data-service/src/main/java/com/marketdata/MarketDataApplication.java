package com.marketdata;

import com.marketdata.verticle.MainVerticle;
import io.vertx.core.Vertx;

public class MarketDataApplication {
    public static void main(String[] args) {
        int port = Integer.parseInt(System.getenv().getOrDefault("HTTP_PORT", "8081"));
        String kafkaBootstrap = System.getenv().getOrDefault("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092");
        Vertx vertx = Vertx.vertx();
        vertx.deployVerticle(new MainVerticle(port, kafkaBootstrap));
    }
}
