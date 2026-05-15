package com.marketdata.verticle;

import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;

public class MainVerticle extends AbstractVerticle {
    private final int port;
    private final String kafkaBootstrap;

    public MainVerticle(int port, String kafkaBootstrap) {
        this.port = port;
        this.kafkaBootstrap = kafkaBootstrap;
    }

    @Override
    public void start(Promise<Void> startPromise) {
        vertx.deployVerticle(new PriceFeedVerticle(kafkaBootstrap))
                .compose(id -> vertx.deployVerticle(new WebSocketBroadcastVerticle(port)))
                .onComplete(startPromise);
    }
}
