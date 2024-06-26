package dev.hieplp.telegram.bot.handler.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.common.model.BlumProfile;
import dev.hieplp.telegram.bot.common.model.CommonProfile;
import dev.hieplp.telegram.bot.handler.BlumHandler;
import dev.hieplp.telegram.bot.service.BlumService;
import dev.hieplp.telegram.bot.service.impl.BlumServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.WebClient;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class BlumHandlerImpl extends BaseHandler implements BlumHandler {

    private static final String GAME_HOST = "https://game-domain.blum.codes/api/v1";

    private static final String GATEWAY_HOST = "https://game-domain.blum.codes/api/v1";

    private static final Map<String, CommonProfile> profiles = new ConcurrentHashMap<>();

    private final WebClient client;

    private final BlumService blumService;

    public BlumHandlerImpl(Vertx vertx) {
        super(vertx);
        this.client = WebClient.create(vertx);
        this.blumService = new BlumServiceImpl(vertx);
    }

    @Override
    public void solveTask(Message<JsonObject> msg) {
        log.info("Solving task: {}", msg.body());
        final var profile = msg.body().mapTo(BlumProfile.class);
    }

    @Override
    public void claim(Message<JsonObject> msg) {
        log.info("Claiming: {}", msg.body());
        final var profile = msg.body().mapTo(BlumProfile.class);
    }

    @Override
    public void play(Message<JsonObject> msg) {
        log.info("Playing: {}", msg.body());
        final var profile = msg.body().mapTo(BlumProfile.class);
    }
}
