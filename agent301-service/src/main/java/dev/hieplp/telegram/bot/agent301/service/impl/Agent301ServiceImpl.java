package dev.hieplp.telegram.bot.agent301.service.impl;

import dev.hieplp.telegram.bot.agent301.config.Profile;
import dev.hieplp.telegram.bot.agent301.service.Agent301Service;
import dev.hieplp.telegram.bot.agent301.util.Agent301Util;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;

import static dev.hieplp.telegram.bot.agent301.verticle.Agent301Verticle.PROFILES;


@Slf4j
public class Agent301ServiceImpl implements Agent301Service {

    private static final String HOST = "https://api.agent301.org";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private static final String R_REFERRER_ID = "referrer_id";
    private static final String R_BALANCE = "balance";
    private static final String R_TICKETS = "tickets";


    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final ConfigService configService = new ConfigServiceImpl();

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public Agent301ServiceImpl(Vertx vertx) {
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

        var profile = this.getProfile(id);

        if (profile.canNotCheckin()) {
            log.warn("It's not time to checkin for profile: {}", id);
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            //
            var req = new JsonObject();
            req.put(R_REFERRER_ID, 0);
            //
            var headers = Agent301Util.getHeaders(profile, req);
            //
            WebUtil.post(vertx, HOST + "/getMe", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Get user info successfully: {}", buffer);

                        var data = Agent301Util.toData(buffer);

                        //
                        var balance = data.getLong(R_BALANCE, 0L);
                        profile.setBalance(balance);

                        //
                        var tickets = data.getLong(R_TICKETS, 0L);
                        profile.setTickets(tickets);

                        //
                        var nextCheckinAt = System.currentTimeMillis() + Duration.ofHours(12).toMillis();
                        profile.setNextCheckinAt(nextCheckinAt);

                        //
                        this.save(profile);

                        //
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Error while getting user info", throwable);

                        var res = new BaseResponse(throwable.getMessage());
                        if (StatusCode.INTERNAL_SERVER_ERROR.equals(res.getStatusCode())){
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
        if (profile.canNotClaim()) {
            log.warn("It's not time to claim for profile: {}", id);
            return;
        }

        //
        var totalSpins = 0;
        for (totalSpins = 0; totalSpins < profile.getTickets(); totalSpins++) {
            Future.await(this.spin(profile));
            ThreadUtil.sleep(Duration.ofSeconds(10).toMillis());
        }
        profile.setTickets(profile.getTickets() - totalSpins);
        log.info("Claimed {} spins for profile: {}", totalSpins, id);
    }

    @Override
    public Future<Void> spin(Profile profile) {
        log.info("Spin for profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var req = new JsonObject();
            //
            var headers = Agent301Util.getHeaders(profile, req);
            //
            WebUtil.post(vertx, HOST + "/wheel/spin", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Spin successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimTasks(String id) {
        log.info("Claim tasks for profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        Future.await(this.getTasks(profile))
                .stream()
                .map(JsonObject.class::cast)
                .forEach(o -> {

                    var type = o.getString("type");
                    var title = o.getString("title");
                    var status = o.getBoolean("is_claimed", true);

                    if (status) {
                        log.debug("Task: {} is already claimed", title);
                    } else {
                        if ("video".equals(type)) {
                            log.debug("Claim video tasks: {} for profile: {}", title, profile.getId());
                            var count = o.getInteger("count", 0);
                            var maxCount = o.getInteger("max_count", 0);
                            for (int i = count; i < maxCount; i++) {
                                Future.await(this.doTask(profile, type));
                                ThreadUtil.sleep(15);
                            }
                        } else {
                            log.debug("Claim tasks: {} for profile: {}", title, profile.getId());
                            Future.await(this.doTask(profile, type));
                            ThreadUtil.sleep(5);
                        }
                    }
                });

        log.info("Claim tasks successfully for profile: {}", profile.getId());
    }

    @Override
    public Future<JsonArray> getTasks(Profile profile) {
        log.info("Get tasks for profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var req = new JsonObject();
            //
            var headers = Agent301Util.getHeaders(profile);
            //
            WebUtil.post(vertx, HOST + "/getTasks", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Get tasks successfully: {}", buffer);
                        var result = Agent301Util.toData(buffer);
                        promise.complete(result.getJsonArray("data"));
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> doTask(Profile profile, String taskType) {
        log.info("Do task: {} for profile: {}", taskType, profile.getId());
        return Future.future(promise -> {
            //
            var req = new JsonObject();
            req.put("type", taskType);
            //
            var headers = Agent301Util.getHeaders(profile, req);
            //
            WebUtil.post(vertx, HOST + "/completeTask", profile, headers, req)
                    .onSuccess(buffer -> {
                        log.debug("Do task successfully: {}", buffer);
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
