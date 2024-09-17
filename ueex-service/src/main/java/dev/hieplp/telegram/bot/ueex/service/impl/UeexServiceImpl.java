package dev.hieplp.telegram.bot.ueex.service.impl;

import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.ueex.config.Egg;
import dev.hieplp.telegram.bot.ueex.config.Profile;
import dev.hieplp.telegram.bot.ueex.config.SceneInfo;
import dev.hieplp.telegram.bot.ueex.service.UeexService;
import dev.hieplp.telegram.bot.ueex.util.UeexUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;

import static dev.hieplp.telegram.bot.ueex.verticle.UeexVerticle.PROFILES;


@Slf4j
public class UeexServiceImpl implements UeexService {

    private static final String HOST = "https://zejlgz.com/api";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final ConfigService configService = new ConfigServiceImpl();

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public UeexServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public void register(String gameId) {
        log.info("Register game: {}", gameId);
        var config = Future.await(configService.getConfig(vertx, gameId));
        config.getProfiles().forEach(baseProfile -> {
            if (PROFILES.containsKey(baseProfile.getId())) {
                log.info("Profile: {} already registered", baseProfile.getId());
                if (baseProfile.getQueryId().equalsIgnoreCase(PROFILES.get(baseProfile.getId()).getQueryId())) {
                    log.info("Profile: {} already registered with same query id", baseProfile.getId());
                } else {
                    log.warn("Profile: {} already registered with different query id", baseProfile.getId());
                    var profile = PROFILES.get(baseProfile.getId());
                    profile.setQueryId(baseProfile.getQueryId());
                    profile.setAccessExpiredAt(0L);
                    this.save(profile);
                }
            } else {
                var profile = new Profile(baseProfile);
                PROFILES.put(profile.getId(), profile);
            }
        });
        log.debug("Profiles: {}", PROFILES);
    }

    @Override
    public Future<Profile> login(String id) {
        log.info("Get user info: {}", id);

        //
        var profile = this.getProfile(id);

        //
        if (profile.isAccessTokenValid()) {
            log.debug("Access token is valid for profile: {}", id);
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            payload.put("init_data", profile.getQueryId());
            //
            var headers = UeexUtil.getHeaders(payload);
            //
            WebUtil.post(vertx, HOST + "/login/tg", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Login response: {}", buffer);

                        var data = UeexUtil.toData(buffer);

                        var token = data.getJsonObject("token");

                        var accessToken = token.getString("token");
                        var accessExpiredAt = token.getLong("token_end_at", 0L);
                        profile.setAccessToken(accessToken);
                        profile.setAccessExpiredAt(Duration.ofSeconds(accessExpiredAt).toMillis());

                        var refreshToken = token.getString("refresh");
                        var refreshExpiredAt = token.getLong("refresh_end_at", 0L);
                        profile.setRefreshToken(refreshToken);
                        profile.setRefreshExpiredAt(Duration.ofMillis(refreshExpiredAt).toMillis());

                        this.save(profile);

                        //
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while getting user info", throwable);

                        var res = new BaseResponse(throwable.getMessage());
                        if (StatusCode.INTERNAL_SERVER_ERROR.equals(res.getStatusCode())) {
                            log.warn("Remove profile: {} because of unauthorized", id);
                            PROFILES.remove(id);
                        }

                        promise.fail(throwable);
                    });
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claim(String id) {
        log.info("Claim profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        Future.await(this.getAssets(profile));

        //
        var scenes = Future.await(this.getSceneInfo(profile));
        scenes.forEach(scene -> {
            Future.await(this.claimScene(profile, scene));
            ThreadUtil.sleep(5);
        });
        log.info("Claimed all scenes for profile: {}", id);
    }

    @Override
    public Future<Void> getAssets(Profile profile) {
        return Future.future(promise -> {
            log.info("Get assets with profile: {}", profile.getId());
            //
            var payload = UeexUtil.getAuthBody(profile);
            //
            var headers = UeexUtil.getHeaders(profile, payload);
            //
            WebUtil.post(vertx, HOST + "/user/assets", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Get assets successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<List<SceneInfo>> getSceneInfo(Profile profile) {
        return Future.future(promise -> {
            log.info("Get scene info with profile: {}", profile.getId());
            //
            var payload = UeexUtil.getAuthBody(profile);
            //
            var headers = UeexUtil.getHeaders(profile, payload);
            //
            WebUtil.post(vertx, HOST + "/scene/info", profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Get scene info successfully: {}", buffer);
                        var scenes = UeexUtil.toDataArray(buffer)
                                .stream()
                                .map(JsonObject.class::cast)
                                .map(sJs -> {
                                    var eggs = sJs.getJsonArray("eggs")
                                            .stream()
                                            .map(JsonObject.class::cast)
                                            .map(eJs -> Egg.builder()
                                                    .id(eJs.getString("id"))
                                                    .uid(eJs.getString("uid"))
                                                    .build())
                                            .toList();

                                    return SceneInfo.builder()
                                            .id(sJs.getString("id"))
                                            .eggs(eggs)
                                            .build();
                                })
                                .toList();
                        promise.complete(scenes);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimScene(Profile profile, SceneInfo sceneInfo) {
        return Future.future(promise -> {
            log.info("Claim scene with profile: {} and scene: {}", profile.getId(), sceneInfo.getId());
            for (var egg : sceneInfo.getEggs()) {
                Future.await(this.claimEgg(profile, egg));
                ThreadUtil.sleep(1);
            }
            promise.complete();
        });
    }

    @Override
    public Future<Void> claimEgg(Profile profile, Egg egg) {
        return Future.future(promise -> {
            log.info("Claim egg with profile: {} and egg: {}", profile.getId(), egg.getId());
            //
            var payload = UeexUtil.getAuthBody(profile);
            payload.put("egg_uid", egg.getUid());
            //
            var headers = UeexUtil.getHeaders(profile, payload);
            //
            var url = HOST + "/scene/egg/reward";
            //
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim egg successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private Profile getProfile(String id) {
        if (!PROFILES.containsKey(id)) {
            throw new NotFoundException(id);
        }
        final var profile = PROFILES.get(id);
        log.debug("Found profile: {}", profile);
        return profile;
    }

    private void save(Profile profile) {
        PROFILES.put(profile.getId(), profile);
        log.debug("Saved profile: {}", profile);
    }

}
