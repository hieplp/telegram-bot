package dev.hieplp.telegram.bot.clayton.verticle;

import dev.hieplp.telegram.bot.clayton.config.Config;
import dev.hieplp.telegram.bot.clayton.config.Event;
import dev.hieplp.telegram.bot.clayton.config.Profile;
import dev.hieplp.telegram.bot.clayton.handle.impl.ClaytonHandlerImpl;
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
public class ClaytonVerticle extends WorkerVerticle<Config> {

    public static Map<String, Profile> PROFILES = new ConcurrentHashMap<>();

    @Override
    public void start(Promise<Void> startPromise) {
        log.info("Start Clayton verticle");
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

        final var handler = new ClaytonHandlerImpl(vertx);

        eb.consumer(EVENT_REGISTER, handler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", EVENT_REGISTER);

        eb.consumer(Event.CLAIM, handler::handleClaim);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM);

        eb.consumer(Event.CHECKIN, handler::handleCheckin);
        log.debug("Registered consumer for event: {} successfully", Event.CHECKIN);

        eb.consumer(Event.PLAY_GAME_512, handler::handlePlayGame512);
        log.debug("Registered consumer for event: {} successfully", Event.PLAY_GAME_512);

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

                        // Schedule a timer to play game 512 all profiles
                        if (config.getGame512DurationInMinutes() > 0) {
                            var playGame512Id = vertx.setPeriodic(getDelay(config.getGame512DurationInMinutes()), (id) -> playGame512All(eb, id));
                            log.debug("Registered timer with id: {}", playGame512Id);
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

    private void playGame512All(EventBus eb, long id) {
        log.info("Play game 512 all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send play game 512 event for profile: {}", profile.getId());
            eb.send(Event.PLAY_GAME_512, profile.getId());
        });
    }

    private void checkinAll(EventBus eb, long id) {
        log.info("Checkin all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send checkin event for profile: {}", profile.getId());
            eb.send(Event.CHECKIN, profile.getId());
        });
    }
}
