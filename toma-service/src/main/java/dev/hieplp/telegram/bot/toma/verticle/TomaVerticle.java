package dev.hieplp.telegram.bot.toma.verticle;

import dev.hieplp.telegram.bot.common.util.VerticleUtil;
import dev.hieplp.telegram.bot.common.verticle.WorkerVerticle;
import dev.hieplp.telegram.bot.toma.config.Config;
import dev.hieplp.telegram.bot.toma.config.Event;
import dev.hieplp.telegram.bot.toma.config.Profile;
import dev.hieplp.telegram.bot.toma.handle.impl.TomaHandlerImpl;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.eventbus.EventBus;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static dev.hieplp.telegram.bot.common.util.VerticleUtil.EVENT_REGISTER;

@Slf4j
public class TomaVerticle extends WorkerVerticle<Config> {

    public static Map<String, Profile> PROFILES = new ConcurrentHashMap<>();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        log.info("Start toma verticle");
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

        final var handler = new TomaHandlerImpl(vertx);

        eb.consumer(EVENT_REGISTER, handler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", EVENT_REGISTER);

        eb.consumer(Event.CLAIM_FARMING, handler::handleClaimFarming);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_FARMING);

        eb.consumer(Event.CLAIM_CHECKIN, handler::handleClaimCheckin);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_CHECKIN);

        eb.consumer(Event.PLAY, handler::handlePlay);
        log.debug("Registered consumer for event: {} successfully", Event.PLAY);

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

                        if (config.getDurationInMinutes() > 0) {
                            // Claim all profiles immediately
                            claimAllFarming(eb, 0);

                            // Schedule a timer to claim all profiles
                            var claimId = vertx.setPeriodic(getDelay(config.getDurationInMinutes()), (id) -> claimAllFarming(eb, id));
                            log.debug("Registered timer with claim id: {}", claimId);
                        }

                        // Schedule a timer to claim all checkin
                        if (config.getCheckinDurationInMinutes() > 0) {
                            var checkinId = vertx.setPeriodic(getDelay(config.getCheckinDurationInMinutes()), (id) -> claimAllCheckin(eb, id));
                            log.debug("Registered timer with checkin id: {}", checkinId);
                        }

                        // Schedule a timer to play games
                        if (config.getPlayDurationInMinutes() > 0) {
                            var playId = vertx.setPeriodic(getDelay(config.getPlayDurationInMinutes()), (id) -> playAll(eb, id));
                            log.debug("Registered timer with play id: {}", playId);
                        }

                        promise.complete();
                    })
                    .onFailure(throwable -> {
                        log.error("Register profiles failed", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    private void claimAllFarming(EventBus eb, long id) {
        log.info("Claim all farming for profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send farming claim event for profile: {}", profile.getId());
            eb.send(Event.CLAIM_FARMING, profile.getId());
        });
    }

    private void claimAllCheckin(EventBus eb, long id) {
        log.info("Claim all checkin for profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send checkin claim event for profile: {}", profile.getId());
            eb.send(Event.CLAIM_CHECKIN, profile.getId());
        });
    }

    private void playAll(EventBus eb, long id) {
        log.info("Play all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send play event for profile: {}", profile.getId());
            eb.send(Event.PLAY, profile.getId());
        });
    }
}
