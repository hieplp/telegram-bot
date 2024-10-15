package dev.hieplp.telegram.bot.common.consumer;

import dev.hieplp.telegram.bot.common.model.CommonConfig;

public interface ApiConsumer {
    ApiConsumer initRouter(CommonConfig config, String reloadEvent);

    void start();
}
