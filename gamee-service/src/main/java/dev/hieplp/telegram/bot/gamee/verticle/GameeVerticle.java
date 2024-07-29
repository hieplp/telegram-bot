package dev.hieplp.telegram.bot.gamee.verticle;

import dev.hieplp.telegram.bot.common.verticle.WorkerVerticle;
import dev.hieplp.telegram.bot.gamee.config.Config;
import dev.hieplp.telegram.bot.gamee.config.Event;
import dev.hieplp.telegram.bot.gamee.config.Profile;
import dev.hieplp.telegram.bot.gamee.handle.impl.GameeHandlerImpl;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.eventbus.EventBus;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class GameeVerticle extends WorkerVerticle<Config> {

    public static Map<String, Profile> PROFILES = new ConcurrentHashMap<>();

    public static Integer MINING_EVENT_ID = 0;

    public static String MINING_EVENT_CODE = null;

    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        log.info("Start Gamee verticle");
        final var config = config().mapTo(Config.class);
        log.debug("Loaded config: {}", config);
        final var eb = vertx.eventBus();
        consumer(eb)
                .onSuccess((consumerRes) -> {
                    log.debug("Consumer worker successfully");

                    //
                    MINING_EVENT_ID = config.getMiningEventId();
                    MINING_EVENT_CODE = config.getMiningEventCode();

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

        final var mqHandler = new GameeHandlerImpl(vertx);

        eb.<List<Profile>>consumer(Event.REGISTER)
                .handler(mqHandler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", Event.REGISTER);

        eb.<String>consumer(Event.CLAIM)
                .handler(mqHandler::handleClaim);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM);

        eb.<String>consumer(Event.CLAIM_ACTIVITIES)
                .handler(mqHandler::handleClaimActivities);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_ACTIVITIES);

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
                            claimAllActivities(eb, 0);
                        }

                        // Schedule a timer to claim all profiles
                        var timerId = vertx.setPeriodic(getDelay(config.getDurationInMinutes()), (id) -> claimAll(eb, id));
                        log.debug("Registered timer with id: {}", timerId);

                        // Schedule a timer to claim all activities
                        var timerIdActivities = vertx.setPeriodic(getDelay(config.getActivityDurationInMinutes()), (id) -> claimAllActivities(eb, id));
                        log.debug("Registered timer with id: {}", timerIdActivities);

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

    private void claimAllActivities(EventBus eb, long id) {
        log.info("Claim all activities with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim activities event for profile: {}", profile.getId());
            eb.send(Event.CLAIM_ACTIVITIES, profile.getId());
        });
    }
}
