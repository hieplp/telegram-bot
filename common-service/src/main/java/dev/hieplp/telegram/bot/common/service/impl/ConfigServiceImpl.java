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

import java.time.Duration;

@Slf4j
public class ConfigServiceImpl implements ConfigService {

    public static String CONF_API_HOST = "https://api-ams.hieplp.dev";
    public static String CONF_API_TOKEN = "";

    @Override
    public Future<BaseConfig> getConfig(Vertx vertx, String gameId) {
        log.info("Get config for game: {}", gameId);
        var config = new CommonConfig();
        config.setConfApiHost(CONF_API_HOST);
        config.setConfigApiToken(CONF_API_TOKEN);
        return this.getConfig(vertx, config, gameId);
    }

    @Override
    public Future<BaseConfig> getConfig(Vertx vertx, CommonConfig config, String gameId) {
        log.info("Get config for game: {} and config: {}", gameId, config);

        // Prepare URL
        var url = config.getConfApiHost() + "/game/game/" + gameId + "/config";

        // Prepare headers
        var headers = MultiMap.caseInsensitiveMultiMap()
                .add("Authorization", "Bearer " + config.getConfigApiToken());

        return Future.future(promise -> {
            WebUtil.getWebClient(vertx, new BaseProfile())
                    .getAbs(url)
                    .putHeaders(headers)
                    .timeout(Duration.ofMinutes(10).toMillis())
                    .send()
                    .onSuccess(body -> {
                        var buffer = body.body();
                        log.debug("Get config for game: {} successfully", gameId);
                        var res = buffer.toJsonObject();
                        var data = res.getJsonObject("data");
                        promise.complete(data.mapTo(BaseConfig.class));
                    })
                    .onFailure(promise::fail);
        });
    }
}
