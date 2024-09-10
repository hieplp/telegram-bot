package dev.hieplp.telegram.bot.common.service;

import dev.hieplp.telegram.bot.common.model.BaseConfig;
import io.vertx.core.Future;
import io.vertx.core.Vertx;

public interface ConfigService {
    Future<BaseConfig> getConfig(Vertx vertx, String gameId);
}
