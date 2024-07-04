package dev.hieplp.telegram.bot.bump.verticle;

import dev.hieplp.telegram.bot.bump.config.Config;
import dev.hieplp.telegram.bot.bump.config.Event;
import dev.hieplp.telegram.bot.bump.config.Profile;
import dev.hieplp.telegram.bot.bump.handle.impl.BumpHandlerImpl;
import dev.hieplp.telegram.bot.common.verticle.WorkerVerticle;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.eventbus.EventBus;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class BumpVerticle extends WorkerVerticle<Config> {

    public static final Map<String, Profile> PROFILES = new ConcurrentHashMap<>();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        log.info("Start Bump verticle");
        final var config = config().mapTo(Config.class);
        log.debug("Loaded config: {}", config);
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
        super.start(startPromise);
    }

    @Override
    protected Future<Void> consumer(EventBus eb) {
        log.info("Registering consumers");

        final var handler = new BumpHandlerImpl(vertx);

        eb.<List<Profile>>consumer(Event.REGISTER)
                .handler(handler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", Event.REGISTER);

        eb.<String>consumer(Event.CLAIM)
                .handler(handler::handleClaim);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM);

        return Future.succeededFuture();
    }

    @Override
    protected Future<Void> producer(EventBus eb, Config config) {
        return Future.future(promise -> {
            log.info("Registering producers");
            eb.request(Event.REGISTER, config.getProfiles())
                    .onSuccess(msg -> {
                        log.debug("Published profile config: {}", config.getProfiles());

                        // Claim all profiles instantly
                        if (config.getRunInstantly()) {
                            claimAll(eb, 0L);
                        }

                        // Schedule a timer to claim all profiles
                        var timerId = vertx.setPeriodic(getDelay(config.getDurationInMinutes()), (periodId) -> claimAll(eb, periodId));
                        log.debug("Registered timer with id: {}", timerId);

                        promise.complete();
                    })
                    .onFailure(throwable -> {
                        log.error("Failed to publish profile config: {}", config.getProfiles());
                        promise.fail(throwable);
                    });
        });
    }

    private void claimAll(EventBus eb, Long periodId) {
        log.info("Claim all profiles with periodId: {}", periodId);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim event for profile: {}", profile.getId());
            eb.request(Event.CLAIM, profile.getId());
        });
    }
}
