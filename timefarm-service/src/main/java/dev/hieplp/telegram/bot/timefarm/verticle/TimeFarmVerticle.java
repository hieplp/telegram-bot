package dev.hieplp.telegram.bot.timefarm.verticle;

import dev.hieplp.telegram.bot.common.util.VerticleUtil;
import dev.hieplp.telegram.bot.common.verticle.WorkerVerticle;
import dev.hieplp.telegram.bot.timefarm.config.Config;
import dev.hieplp.telegram.bot.timefarm.config.Event;
import dev.hieplp.telegram.bot.timefarm.config.Profile;
import dev.hieplp.telegram.bot.timefarm.handle.impl.TimeFarmHandlerImpl;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.eventbus.EventBus;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static dev.hieplp.telegram.bot.common.util.VerticleUtil.EVENT_REGISTER;

@Slf4j
public class TimeFarmVerticle extends WorkerVerticle<Config> {

    public static Map<String, Profile> PROFILES = new ConcurrentHashMap<>();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        log.info("Start Arix verticle");
        final var config = config().mapTo(Config.class);
        final var eb = vertx.eventBus();
        consumer(eb)
                .onSuccess((consumerRes) -> {
                    log.debug("Consumer worker successfully");
                    producer(eb, config)
                            .onSuccess((producerRes) -> {
                                log.debug("Producer worker: {} successfully", this.getClass().getName());
                                startPromise.complete();
                            })
                            .onFailure(startPromise::fail);
                })
                .onFailure(startPromise::fail);
    }

    @Override
    protected Future<Void> consumer(EventBus eb) {
        log.info("Registering consumers");

        final var handler = new TimeFarmHandlerImpl(vertx);

        eb.consumer(EVENT_REGISTER, handler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", EVENT_REGISTER);

        eb.consumer(Event.CLAIM, handler::handleClaim);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM);

        eb.consumer(Event.CHECKIN, handler::handleCheckin);
        log.debug("Registered consumer for event: {} successfully", Event.CHECKIN);

        eb.consumer(Event.UPGRADE_LEVEL, handler::handleUpgradeLevel);
        log.debug("Registered consumer for event: {} successfully", Event.UPGRADE_LEVEL);

        eb.consumer(Event.CLAIM_TASKS, handler::handleClaimTasks);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_TASKS);

        // Publish a web server
        VerticleUtil.startApi(vertx, config().mapTo(Config.class));

        return Future.succeededFuture();
    }

    @Override
    protected Future<Void> producer(EventBus eb, Config config) {
        return Future.future(promise -> {
            log.info("Registering producers");
            eb.request(EVENT_REGISTER, config.getGameId())
                    .onSuccess(message -> {
                        log.debug("Register profiles successfully");

                        // Schedule a timer to reload profiles
                        if (config.getReloadInMinutes() > 0) {
                            var reloadId = vertx.setPeriodic(getDelay(config.getReloadInMinutes()), (id) -> {
                                log.info("Reload profiles with id: {}", id);
                                eb.request(EVENT_REGISTER, config.getGameId());
                            });
                            log.debug("Registered timer with id: {}", reloadId);
                        }

                        // Schedule a timer to claim all profiles
                        if (config.getDurationInMinutes() > 0) {
                            //
                            claimAll(eb, 0);

                            //
                            var claimId = vertx.setPeriodic(getDelay(config.getDurationInMinutes()), (id) -> claimAll(eb, id));
                            log.debug("Registered timer with id: {}", claimId);
                        }

                        // Schedule a timer to check in all profiles
                        if (config.getCheckinDurationInMinutes() > 0) {
                            var checkinId = vertx.setPeriodic(getDelay(config.getCheckinDurationInMinutes()), (id) -> checkinAll(eb, id));
                            log.debug("Registered timer with id: {}", checkinId);
                        }

                        // Schedule a timer to upgrade level all profiles
                        if (config.getUpgradeDurationInMinutes() > 0) {
                            var upgradeLevelId = vertx.setPeriodic(getDelay(config.getUpgradeDurationInMinutes()), (id) -> upgradeLevelAll(eb, id));
                            log.debug("Registered timer with id: {}", upgradeLevelId);
                        }

                        // Schedule a timer to claim tasks all profiles
                        if (config.getTaskDurationInMinutes() > 0) {
                            var claimTasksId = vertx.setPeriodic(getDelay(config.getTaskDurationInMinutes()), (id) -> claimTasksAll(eb, id));
                            log.debug("Registered timer with id: {}", claimTasksId);
                        }

                        promise.complete();
                    })
                    .onFailure(throwable -> {
                        log.error("Register profiles failed", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    private void claimAll(EventBus eb, long id) {
        log.info("Claim all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim event for profile: {}", profile.getId());
            eb.send(Event.CLAIM, profile.getId());
        });
    }

    private void checkinAll(EventBus eb, long id) {
        log.info("Checkin all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send checkin event for profile: {}", profile.getId());
            eb.send(Event.CHECKIN, profile.getId());
        });
    }

    private void upgradeLevelAll(EventBus eb, long id) {
        log.info("Upgrade level all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send upgrade level event for profile: {}", profile.getId());
            eb.send(Event.UPGRADE_LEVEL, profile.getId());
        });
    }

    private void claimTasksAll(EventBus eb, long id) {
        log.info("Claim tasks all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim tasks event for profile: {}", profile.getId());
            eb.send(Event.CLAIM_TASKS, profile.getId());
        });
    }
}
