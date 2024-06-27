package dev.hieplp.telegram.bot.common.handler;

import io.vertx.core.Vertx;
import io.vertx.core.eventbus.Message;

public abstract class BaseHandler {

    protected Vertx vertx;

    public BaseHandler(final Vertx vertx) {
        this.vertx = vertx;
    }

    protected void success(Message<?> msg) {
        msg.reply("OK");
    }
}
