package dev.hieplp.telegram.bot.common.handler;

import io.vertx.core.Vertx;

public abstract class BaseHandler {

    protected Vertx vertx;

    public BaseHandler(final Vertx vertx) {
        this.vertx = vertx;
    }
}
