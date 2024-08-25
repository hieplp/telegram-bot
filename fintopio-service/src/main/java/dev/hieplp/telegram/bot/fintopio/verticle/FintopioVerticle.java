package dev.hieplp.telegram.bot.fintopio.verticle;


import dev.hieplp.telegram.bot.common.verticle.WorkerVerticle;
import dev.hieplp.telegram.bot.fintopio.config.Config;
import dev.hieplp.telegram.bot.fintopio.config.Event;
import dev.hieplp.telegram.bot.fintopio.config.Profile;
import dev.hieplp.telegram.bot.fintopio.handler.impl.FintopioHandlerImpl;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.eventbus.EventBus;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class FintopioVerticle extends WorkerVerticle<Config> {

    public static Map<String, Profile> PROFILES = new ConcurrentHashMap<>();

    @Override
    public void start(Promise<Void> startPromise) {
        log.info("Start Kolo verticle");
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

        final var handler = new FintopioHandlerImpl(vertx);

        eb.consumer(Event.REGISTER, handler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", Event.REGISTER);

        eb.consumer(Event.CLAIM_MINING, handler::handleClaimMining);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_MINING);

        eb.consumer(Event.CLAIM_CHECKIN, handler::handleClaimCheckin);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_CHECKIN);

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
                            claimMining(eb, 0);
                        }

                        // Schedule a timer to claim all mining
                        var claimId = vertx.setPeriodic(getDelay(config.getDurationInMinutes()), (id) -> claimMining(eb, id));
                        log.debug("Registered timer with id: {}", claimId);

                        // Schedule a timer to claim all checkins
                        var claimCheckinId = vertx.setPeriodic(getDelay(config.getCheckinDurationInMinutes()), (id) -> claimCheckin(eb, id));
                        log.debug("Registered timer with id: {}", claimCheckinId);

                        promise.complete();
                    })
                    .onFailure(throwable -> {
                        log.error("Register profiles failed", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    private void claimMining(EventBus eb, long id) {
        log.info("Claim mining all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim mining event for profile: {}", profile.getId());
            eb.send(Event.CLAIM_MINING, profile.getId());
        });
    }

    private void claimCheckin(EventBus eb, long id) {
        log.info("Claim checkin all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim checkin event for profile: {}", profile.getId());
            eb.send(Event.CLAIM_CHECKIN, profile.getId());
        });
    }

}
