package dev.hieplp.telegram.bot.blum.verticle;


import dev.hieplp.telegram.bot.blum.config.Config;
import dev.hieplp.telegram.bot.blum.config.Event;
import dev.hieplp.telegram.bot.blum.config.Profile;
import dev.hieplp.telegram.bot.blum.handler.impl.BlumHandlerImpl;
import dev.hieplp.telegram.bot.common.util.VerticleUtil;
import dev.hieplp.telegram.bot.common.verticle.WorkerVerticle;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.eventbus.EventBus;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static dev.hieplp.telegram.bot.common.util.VerticleUtil.EVENT_REGISTER;

@Slf4j
public class BlumVerticle extends WorkerVerticle<Config> {

    public static Map<String, Profile> PROFILES = new ConcurrentHashMap<>();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        log.info("Start Blum verticle");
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

        final var handler = new BlumHandlerImpl(vertx);

        eb.consumer(EVENT_REGISTER, handler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", EVENT_REGISTER);

        eb.consumer(Event.CLAIM, handler::handleClaim);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM);

        eb.consumer(Event.CHECKIN, handler::handleCheckin);
        log.debug("Registered consumer for event: {} successfully", Event.CHECKIN);

        eb.consumer(Event.CLAIM_TASKS, handler::handleClaimTasks);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_TASKS);

        eb.consumer(Event.PLAY_ALL_GAMES, handler::handlePlayAllGames);
        log.debug("Registered consumer for event: {} successfully", Event.PLAY_ALL_GAMES);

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

                        // Schedule a timer to claim all tasks
                        if (config.getTaskDurationInMinutes() > 0) {
                            var claimTaskId = vertx.setPeriodic(getDelay(config.getTaskDurationInMinutes()), (id) -> claimTasks(eb, id));
                            log.debug("Registered timer with id: {}", claimTaskId);
                        }

                        // Schedule a timer to claim all checkin
                        if (config.getCheckinDurationInMinutes() > 0) {
                            var claimCheckinId = vertx.setPeriodic(getDelay(config.getCheckinDurationInMinutes()), (id) -> claimCheckin(eb, id));
                            log.debug("Registered timer with id: {}", claimCheckinId);
                        }

                        // Schedule a timer to play games
                        if (config.getPlayDurationInMinutes() > 0) {
                            //
                            this.playAllGames(eb, 0);

                            //
                            var playId = vertx.setPeriodic(getDelay(config.getPlayDurationInMinutes()), (id) -> playAllGames(eb, id));
                            log.debug("Registered timer with id: {}", playId);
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

    private void claimTasks(EventBus eb, long id) {
        log.info("Claim all tasks with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim tasks event for profile: {}", profile.getId());
            eb.send(Event.CLAIM_TASKS, profile.getId());
        });
    }

    private void claimCheckin(EventBus eb, long id) {
        log.info("Claim all checkin with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send checkin event for profile: {}", profile.getId());
            eb.send(Event.CHECKIN, profile.getId());
        });
    }

    private void playAllGames(EventBus eb, long id) {
        log.info("Play all games with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send play all games event for profile: {}", profile.getId());
            eb.send(Event.PLAY_ALL_GAMES, profile.getId());
        });
    }

}
