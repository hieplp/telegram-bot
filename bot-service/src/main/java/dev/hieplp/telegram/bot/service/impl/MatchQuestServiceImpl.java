package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.constant.StatusCode;
import dev.hieplp.telegram.bot.common.model.MatchQuestProfile;
import dev.hieplp.telegram.bot.common.util.ClientUtil;
import dev.hieplp.telegram.bot.service.MatchQuestService;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class MatchQuestServiceImpl implements MatchQuestService {

    private static final String HOST = "https://tgapp-api.matchain.io/api/tgapp/v1";

    private static final Map<String, MatchQuestProfile> profiles = new ConcurrentHashMap<>();

    private final Vertx vertx;

    public MatchQuestServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public void register(List<MatchQuestProfile> matchQuestProfiles) {
        log.info("Registering MatchQuest profiles: {}", matchQuestProfiles);
        matchQuestProfiles.forEach(profile -> {
            log.info("Registering MatchQuest profile: {}", profile);
            String decoded = URLDecoder.decode(profile.getQueryId(), StandardCharsets.UTF_8);
            String[] params = decoded.split("&");

            String userData = null;
            for (String param : params) {
                if (param.startsWith("user=")) {
                    userData = param.substring(5);
                    break;
                }
            }

            if (ObjectUtils.isNotEmpty(userData)) {
                var user = new JsonObject(userData);
                profile
                        .setUid(user.getLong("id"))
                        .setFirstName(user.getString("first_name"))
                        .setLastName(user.getString("last_name"))
                        .setUsername(user.getString("username"));
            }

            profiles.put(profile.getPhone(), profile);
        });
    }

    @Override
    public void claim(String phone) {
        log.info("Claiming token for phone: {}", phone);

        var profile = profiles.get(phone);

        if (ObjectUtils.isEmpty(profile)) {
            log.info("MatchQuest profile is not found for phone: {}", phone);
            return;
        }

        login(phone, profile)
                .onSuccess((result) -> {
                    log.info("Logged in MatchQuest for phone: {} with result: {}", phone, result);
                })
                .onFailure((err) -> log.error("Failed to login MatchQuest for phone: {}", phone));
    }

    @Override
    public Future<MatchQuestProfile> login(String phone, MatchQuestProfile profile) {
        log.info("Logging in MatchQuest for phone: {} with profile: {}", phone, profile);

        var promise = Promise.<MatchQuestProfile>promise();

        var header = getHeaders();

        var payload = new JsonObject();
        payload.put("uid", profile.getUid());
        payload.put("first_name", profile.getFirstName());
        payload.put("last_name", profile.getLastName());
        payload.put("username", profile.getUsername());
        payload.put("tg_login_params", profile.getQueryId());

        ClientUtil.getWebClient(vertx, profile)
                .postAbs(HOST + "/user/login")
                .putHeaders(header)
                .sendJsonObject(payload)
                .onSuccess((res) -> {
                    if (!StatusCode.SUCCESS.equals(res.statusCode())) {
                        throw new RuntimeException("Failed to login MatchQuest for phone: " + phone + ", status code: " + res.statusCode());
                    }

                    var body = res.bodyAsJsonObject();

                    promise.complete(profile);
                })
                .onFailure((err) -> {
                    log.error("Failed to login MatchQuest for phone: {}", phone, err);
                    promise.fail(err);
                });

        return promise.future();
    }

    private MultiMap getHeaders() {
        final var headers = MultiMap.caseInsensitiveMultiMap();
        headers.add("host", "tgapp-api.matchain.io");
        headers.add("connection", "keep-alive");
        headers.add("accept", "application/json, text/plain, */*");
        headers.add("user-agent", "Mozilla/5.0 (Linux; Android 10; Redmi 4A / 5A Build/QQ3A.200805.001; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/86.0.4240.185 Mobile Safari/537.36");
        headers.add("content-type", "application/json");
        headers.add("origin", "https://tgapp.matchain.io");
        headers.add("x-requested-with", "tw.nekomimi.nekogram");
        headers.add("sec-fetch-site", "same-site");
        headers.add("sec-fetch-mode", "cors");
        headers.add("sec-fetch-dest", "empty");
        headers.add("referer", "https://tgapp.matchain.io/");
        headers.add("accept-language", "en,en-US;q=0.9");
        return headers;
    }
}
