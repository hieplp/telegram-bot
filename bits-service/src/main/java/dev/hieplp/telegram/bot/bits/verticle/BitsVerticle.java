package dev.hieplp.telegram.bot.bits.verticle;

import dev.hieplp.telegram.bot.bits.config.Config;
import dev.hieplp.telegram.bot.bits.config.Event;
import dev.hieplp.telegram.bot.bits.config.Profile;
import dev.hieplp.telegram.bot.bits.handle.impl.BitsHandlerImpl;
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
public class BitsVerticle extends WorkerVerticle<Config> {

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

        final var handler = new BitsHandlerImpl(vertx);

        eb.consumer(EVENT_REGISTER, handler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", EVENT_REGISTER);

        eb.consumer(Event.CLAIM_TASKS, handler::handleClaimTasks);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_TASKS);

        eb.consumer(Event.TRADE, handler::handleTrade);
        log.debug("Registered consumer for event: {} successfully", Event.TRADE);

        eb.consumer(Event.CHECK_IN, handler::handleCheckIn);
        log.debug("Registered consumer for event: {} successfully", Event.CHECK_IN);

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

                        // Schedule a timer to check in all profiles
                        if (config.getTradeDurationInMinutes() > 0) {
                            this.tradeAll(eb, 0);

                            var tradeId = vertx.setPeriodic(getDelay(config.getTradeDurationInMinutes()), (id) -> tradeAll(eb, id));
                            log.debug("Registered timer with id: {}", tradeId);
                        }

                        // Schedule a timer to check in all profiles
                        if (config.getCheckinDurationInMinutes() > 0) {
                            var checkInId = vertx.setPeriodic(getDelay(config.getCheckinDurationInMinutes()), (id) -> checkInAll(eb, id));
                            log.debug("Registered timer with id: {}", checkInId);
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

    private void claimTasksAll(EventBus eb, long id) {
        log.info("Claim tasks all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim tasks event for profile: {}", profile.getId());
            eb.send(Event.CLAIM_TASKS, profile.getId());
        });
    }

    private void tradeAll(EventBus eb, long id) {
        log.info("Trade all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send trade event for profile: {}", profile.getId());
            eb.send(Event.TRADE, profile.getId());
        });
    }

    private void checkInAll(EventBus eb, long id) {
        log.info("Check in all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send check in event for profile: {}", profile.getId());
            eb.send(Event.CHECK_IN, profile.getId());
        });
    }
}
