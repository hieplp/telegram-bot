package dev.hieplp.telegram.bot.uxuy.handler;

import dev.hieplp.telegram.bot.common.model.BaseProfile;
import io.vertx.core.eventbus.Message;

public interface ProfileHandler {
    void register(Message<String> msg);

    void update(Message<BaseProfile> msg);
}
