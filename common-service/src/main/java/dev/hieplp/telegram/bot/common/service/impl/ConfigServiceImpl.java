package dev.hieplp.telegram.bot.common.service.impl;

import dev.hieplp.telegram.bot.common.model.BaseConfig;
import dev.hieplp.telegram.bot.common.model.BaseProfile;
import dev.hieplp.telegram.bot.common.model.CommonConfig;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Vertx;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ConfigServiceImpl implements ConfigService {

    public static String CONF_API_HOST = "https://api-airdrop.hieplp.dev";

    @Override
    public Future<BaseConfig> getConfig(Vertx vertx, String gameId) {
        log.info("Get config for game: {}", gameId);
        var config = new CommonConfig();
        config.setConfApiHost(CONF_API_HOST);
        return this.getConfig(vertx, config, gameId);
    }

    @Override
    public Future<BaseConfig> getConfig(Vertx vertx, CommonConfig config, String gameId) {
        log.info("Get config for game: {}", gameId);
        var url = config.getConfApiHost() + "/external-games/" + gameId + "/config";
        return WebUtil.get(vertx, url, new BaseProfile(), MultiMap.caseInsensitiveMultiMap())
                .map(buffer -> {
                    log.debug("Get config for game: {} successfully", gameId);
                    var res = buffer.toJsonObject();
                    var data = res.getJsonObject("data");
                    return data.mapTo(BaseConfig.class);
                });
    }
}
