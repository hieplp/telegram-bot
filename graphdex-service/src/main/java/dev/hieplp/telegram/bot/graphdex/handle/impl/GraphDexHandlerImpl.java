package dev.hieplp.telegram.bot.graphdex.handle.impl;

import dev.hieplp.telegram.bot.common.handler.BaseHandler;
import dev.hieplp.telegram.bot.graphdex.handle.GraphDexHandler;
import dev.hieplp.telegram.bot.graphdex.service.GraphDexService;
import dev.hieplp.telegram.bot.graphdex.service.impl.GraphDexServiceImpl;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class GraphDexHandlerImpl extends BaseHandler implements GraphDexHandler {

    private final GraphDexService service;

    public GraphDexHandlerImpl(Vertx vertx) {
        super(vertx);
        service = new GraphDexServiceImpl(vertx);
    }

    @Override
    public void handleRegister(Message<String> msg) {
        log.info("Handle profile register: {}", msg.body());
        service.register(msg.body());
        success(msg);
    }

    @Override
    public void handleClaim(Message<String> msg) {
        log.info("Handle profile claim: {}", msg.body());
        service.claimJob(msg.body());
        success(msg);
    }

    @Override
    public void handleClaimTasks(Message<String> msg) {
        log.info("Handle profile claim tasks: {}", msg.body());
        service.claimTasks(msg.body());
        success(msg);
    }
}
