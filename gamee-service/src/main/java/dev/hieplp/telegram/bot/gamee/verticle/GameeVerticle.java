package dev.hieplp.telegram.bot.gamee.verticle;

import dev.hieplp.telegram.bot.common.constants.ConfigName;
import dev.hieplp.telegram.bot.common.verticle.WorkerVerticle;
import dev.hieplp.telegram.bot.gamee.config.Event;
import dev.hieplp.telegram.bot.gamee.config.Profile;
import dev.hieplp.telegram.bot.gamee.handle.impl.GameeHandlerImpl;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.eventbus.EventBus;
import io.vertx.core.json.JsonArray;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class GameeVerticle extends WorkerVerticle {

    public static Map<String, Profile> PROFILES = new ConcurrentHashMap<>();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        final var eb = vertx.eventBus();
        consumer(eb)
                .onSuccess((consumerRes) -> {
                    log.debug("Consumer worker successfully");
                    producer(eb)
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

        eb.<JsonArray>consumer(Event.REGISTER)
                .handler(mqHandler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", Event.REGISTER);

        eb.<String>consumer(Event.CLAIM)
                .handler(mqHandler::handleClaim);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM);

        return Future.succeededFuture();
    }

    @Override
    protected Future<Void> producer(EventBus eb) {
        return Future.future(promise -> {
            log.info("Registering producers");

            var profileConfig = config().getJsonArray(ConfigName.PROFILES);
            log.debug("Loaded profile config: {}", profileConfig);

            eb.request(Event.REGISTER, profileConfig)
                    .onSuccess(message -> {
                        log.debug("Register profiles successfully");

                        // Claim all profiles instantly
                        if (runInstantly()) {
                            claimAll(eb, 0);
                        }

                        // Schedule a timer to claim all profiles
                        var timerId = vertx.setPeriodic(getDelay(), (id) -> claimAll(eb, id));
                        log.debug("Registered timer with id: {}", timerId);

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
}
