package dev.hieplp.telegram.bot.notpixel.service.impl;

import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
import dev.hieplp.telegram.bot.common.util.RandomUtil;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.notpixel.config.MineInfo;
import dev.hieplp.telegram.bot.notpixel.config.Profile;
import dev.hieplp.telegram.bot.notpixel.config.Task;
import dev.hieplp.telegram.bot.notpixel.service.NotPixelService;
import dev.hieplp.telegram.bot.notpixel.util.NotPixelUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;

import static dev.hieplp.telegram.bot.notpixel.verticle.NotPixelVerticle.PROFILES;


@Slf4j
public class NotPixelServiceImpl implements NotPixelService {

    private static final String HOST = "https://notpx.app/api/v1";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final ConfigService configService = new ConfigServiceImpl();

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public NotPixelServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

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

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public Future<Profile> login(String id) {
        return Future.future(promise -> {
            log.info("Get user info: {}", id);

            var profile = this.getProfile(id);

            var headers = NotPixelUtil.getHeaders(profile);

            var url = HOST + "/users/me";

            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get user info successfully: {}", buffer);
                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Get user info failed", throwable);

                        // Check if profile is unauthorized
                        var res = new BaseResponse(throwable.getMessage());
                        if (StatusCode.UNAUTHORIZED.equals(res.getStatusCode())) {
                            log.warn("Profile: {} is unauthorized", id);
                            PROFILES.remove(id);
                        }

                        promise.fail(throwable);
                    });
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void paint(String id) {
        log.info("Paint with profile: {}", id);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void mine(String id) {
        log.info("Mine with profile: {}", id);

        var profile = Future.await(this.login(id));
        if (profile.canNotMine()) {
            log.warn("Profile: {} can not mine", id);
            return;
        }

        var mineInfo = Future.await(this.getMineInfo(profile));

        var totalMine = mineInfo.getFromStart() * mineInfo.getSpeedPerSecond();
        if (totalMine < 0.3) {
            log.warn("Total mine is too low: {}", totalMine);
            return;
        }

        this.claimMine(profile)
                .onSuccess(v -> log.debug("Claimed mine for profile: {}", id))
                .onFailure(throwable -> log.error("Claim mine failed", throwable));
    }

    @Override
    public Future<MineInfo> getMineInfo(Profile profile) {
        return Future.future(promise -> {
            log.info("Get mine info with profile: {}", profile.getId());
            var headers = NotPixelUtil.getHeaders(profile);
            var url = HOST + "/mining/status";
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get mine info successfully: {}", buffer);

                        var data = NotPixelUtil.toData(buffer);

                        var speedPerSecond = data.getDouble("speedPerSecond", 0.0);
                        var fromStart = data.getLong("fromStart", 0L);
                        var claimed = data.getInteger("claimed", 0);

                        promise.complete(MineInfo.builder()
                                .speedPerSecond(speedPerSecond)
                                .fromStart(fromStart)
                                .claimed(claimed)
                                .build());
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimMine(Profile profile) {
        return Future.future(promise -> {
            log.info("Claim mine with profile: {}", profile.getId());
            var headers = NotPixelUtil.getHeaders(profile);
            var url = HOST + "/mining/claim";
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Claim mine successfully: {}", buffer);
                        profile.setNextMineAt(System.currentTimeMillis() + Duration.ofHours(2).toMillis());
                        this.save(profile);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimCoin(String id) {
        log.info("Claim coin with profile: {}", id);

        //
        var profile = Future.await(this.login(id));

        //
        profile = Future.await(this.getMiningInfo(profile));

        //
        profile = Future.await(this.getGameInfo(profile));

        var total = profile.getCoinPoolLeft();
        while (total > 0) {
            var collectAmount = RandomUtil.randomInt(60, 70);
            Future.await(this.claimCoin(profile, collectAmount));
            total -= collectAmount;
            ThreadUtil.sleep(2);
        }

        //
        log.info("Claimed coin for profile: {}", id);
    }

    @Override
    public Future<Profile> getMiningInfo(Profile profile) {
        log.info("Get mining info with profile: {}", profile.getId());
        return Future.future(promise -> {
            var headers = NotPixelUtil.getHeaders(profile);
            var url = HOST + "/mine/getMineInfo?";
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get mining info successfully: {}", buffer);
                        var data = NotPixelUtil.toData(buffer);

                        var balance = Long.valueOf(data.getString("getCoin", "0"));
                        profile.setBalance(balance);

                        this.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Profile> getGameInfo(Profile profile) {
        log.info("Get game info with profile: {}", profile.getId());
        return Future.future(promise -> {
            var headers = NotPixelUtil.getHeaders(profile);
            var url = HOST + "/user_game_level/GetGameInfo?";
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get game info successfully: {}", buffer);
                        var data = NotPixelUtil.toData(buffer);

                        var collectSeqNo = data.getInteger("collectSeqNo", 0);
                        profile.setCollectSeqNo(collectSeqNo);

                        var totalEarn = Long.valueOf(data.getString("totalEarn", "0"));
                        profile.setTotalEarn(totalEarn);

                        var coinPoolLeft = Long.valueOf(data.getString("coinPoolLeft", "0"));
                        profile.setCoinPoolLeft(coinPoolLeft);

                        this.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimCoin(Profile profile, int collectAmount) {
        log.info("Claim coin for profile: {}", profile.getId());
        return Future.future(promise -> {
            var hash = NotPixelUtil.getHash(collectAmount, profile.getCollectSeqNo());

            //
            var payload = new JsonObject();

            //
            var headers = NotPixelUtil.getHeaders(profile, payload);

            //
            var url = HOST + "/user_game/collectCoin?collectAmount=" + collectAmount + "&collectSeqNo=" + profile.getCollectSeqNo() + "&hashCode=" + hash;

            //
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim coin successfully: {}", buffer);

                        //
                        var data = new JsonObject(buffer);

                        //
                        var code = data.getInteger("code");
                        if (code == -1) {
                            log.warn("Claim coin failed: {}", profile.getId());
                            promise.fail("Claim coin failed");
                            return;
                        }

                        //
                        data = data.getJsonObject("data");

                        //
                        var collectSeqNo = data.getInteger("collectSeqNo", 0);
                        profile.setCollectSeqNo(collectSeqNo);

                        this.save(profile);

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
        var tasks = Future.await(this.getTasks(profile));

        //
        tasks.forEach(task -> {
            if (task.isCompleted()) {
                log.debug("Task: {} already completed", task.getName());
                return;
            }

            Future.await(this.claimTask(profile, task));
            ThreadUtil.sleep(5);
        });

        //
        log.info("Claimed all tasks for profile: {}", id);
    }

    @Override
    public Future<List<Task>> getTasks(Profile profile) {
        log.info("Get tasks with profile: {}", profile.getId());
        return Future.future(promise -> {
            //
            var headers = NotPixelUtil.getHeaders(profile);
            //
            var url = HOST + "/task/lists?";
            //
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.debug("Get tasks successfully: {}", buffer);
                        var data = NotPixelUtil.toData(buffer);
                        var tasks = data.getJsonArray("lists").stream()
                                .map(JsonObject.class::cast)
                                .map(Task::new)
                                .toList();
                        promise.complete(tasks);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public Future<Void> claimTask(Profile profile, Task task) {
        log.info("Claim task with profile: {} and task: {}", profile.getId(), task.getName());
        return Future.future(promise -> {
            //
            var payload = new JsonObject();
            //
            var headers = NotPixelUtil.getHeaders(profile, payload);
            //
            var url = HOST + "/task/finish_task?id=" + task.getId();
            //
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim task successfully: {}", buffer);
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
