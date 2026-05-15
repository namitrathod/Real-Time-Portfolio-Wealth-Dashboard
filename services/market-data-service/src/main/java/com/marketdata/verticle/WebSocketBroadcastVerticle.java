package com.marketdata.verticle;

import io.vertx.core.AbstractVerticle;
import io.vertx.core.http.HttpServer;
import io.vertx.core.http.ServerWebSocket;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.handler.BodyHandler;
import io.vertx.ext.web.handler.CorsHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class WebSocketBroadcastVerticle extends AbstractVerticle {
    private static final Logger log = LoggerFactory.getLogger(WebSocketBroadcastVerticle.class);
    private final int port;
    private final Set<ServerWebSocket> clients = ConcurrentHashMap.newKeySet();

    public WebSocketBroadcastVerticle(int port) {
        this.port = port;
    }

    @Override
    public void start() {
        Router router = Router.router(vertx);
        router.route().handler(CorsHandler.create()
                .addOrigin("http://localhost:3000")
                .allowedMethod(io.vertx.core.http.HttpMethod.GET)
                .allowedMethod(io.vertx.core.http.HttpMethod.OPTIONS)
                .allowedHeader("*"));
        router.route().handler(BodyHandler.create());
        router.get("/health").handler(ctx -> ctx.response().end("OK"));
        router.get("/ws/prices").handler(ctx -> {
            if (!ctx.request().canUpgradeToWebSocket()) {
                ctx.response().setStatusCode(400).end("WebSocket required");
                return;
            }
            ctx.request().toWebSocket()
                    .onSuccess(ws -> {
                        clients.add(ws);
                        log.info("WebSocket client connected, total: {}", clients.size());
                        ws.closeHandler(v -> clients.remove(ws));
                        ws.exceptionHandler(e -> clients.remove(ws));
                    })
                    .onFailure(err -> ctx.response().setStatusCode(500).end(err.getMessage()));
        });

        vertx.eventBus().<JsonObject>consumer("price.feed", msg -> {
            String payload = msg.body().encode();
            clients.removeIf(ws -> !ws.isClosed());
            clients.forEach(ws -> {
                if (!ws.isClosed()) ws.writeTextMessage(payload);
            });
        });

        HttpServer server = vertx.createHttpServer();
        server.requestHandler(router).listen(port, ar -> {
            if (ar.succeeded()) log.info("Market data WS server on port {}", port);
            else log.error("Failed to start server", ar.cause());
        });
    }
}
