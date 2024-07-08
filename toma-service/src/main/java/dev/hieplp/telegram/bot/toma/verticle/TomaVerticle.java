package dev.hieplp.telegram.bot.toma.verticle;

import dev.hieplp.telegram.bot.common.verticle.WorkerVerticle;
import dev.hieplp.telegram.bot.toma.config.Config;
import dev.hieplp.telegram.bot.toma.config.Event;
import dev.hieplp.telegram.bot.toma.config.Profile;
import dev.hieplp.telegram.bot.toma.handle.impl.TomaHandlerImpl;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.eventbus.EventBus;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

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

        eb.<List<Profile>>consumer(Event.REGISTER)
                .handler(handler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", Event.REGISTER);

        eb.<String>consumer(Event.CLAIM)
                .handler(handler::handleClaim);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM);

        eb.<String>consumer(Event.PLAY)
                .handler(handler::handlePlay);
        log.debug("Registered consumer for event: {} successfully", Event.PLAY);

        return Future.succeededFuture();
    }

    @Override
    protected Future<Void> producer(EventBus eb, Config config) {
        return Future.future(promise -> {
            log.info("Registering producers");
            eb.request(Event.REGISTER, config.getProfiles())
                    .onSuccess(message -> {
                        log.debug("Register profiles successfully");

                        // Claim all profiles instantly
                        if (config.getRunInstantly()) {
                            claimAll(eb, 0);
                            //playAll(eb, 0);
                        }

                        // Schedule a timer to claim all profiles
                        var claimId = vertx.setPeriodic(getDelay(config.getDurationInMinutes()), (id) -> claimAll(eb, id));
                        log.debug("Registered timer with claim id: {}", claimId);

                        // Schedule a timer to play games
                        var playId = vertx.setPeriodic(getDelay(config.getDurationInMinutes()), (id) -> playAll(eb, id));
                        log.debug("Registered timer with play id: {}", playId);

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

    private void playAll(EventBus eb, long id) {
        log.info("Play all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send play event for profile: {}", profile.getId());
            eb.send(Event.PLAY, profile.getId());
        });
    }
}
