package dev.hieplp.telegram.bot.cyberfinance.verticle;


import dev.hieplp.telegram.bot.common.verticle.WorkerVerticle;
import dev.hieplp.telegram.bot.cyberfinance.config.Config;
import dev.hieplp.telegram.bot.cyberfinance.config.Event;
import dev.hieplp.telegram.bot.cyberfinance.config.Profile;
import dev.hieplp.telegram.bot.cyberfinance.handler.impl.CyberFinanceHandlerImpl;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.eventbus.EventBus;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class CyberFinanceVerticle extends WorkerVerticle<Config> {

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

        final var handler = new CyberFinanceHandlerImpl(vertx);

        eb.consumer(Event.REGISTER, handler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", Event.REGISTER);

        eb.consumer(Event.CLAIM_MINING, handler::handleClaimMining);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_MINING);

        eb.consumer(Event.CLAIM_TASKS, handler::handleClaimTasks);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_TASKS);

        eb.consumer(Event.WATCH_ADS, handler::handleWatchAds);
        log.debug("Registered consumer for event: {} successfully", Event.WATCH_ADS);

        eb.consumer(Event.BOOST, handler::handleBoost);
        log.debug("Registered consumer for event: {} successfully", Event.BOOST);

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
//                            claimmining(eb, 0);
//                            claimTasks(eb, 0);
//                            watchAds(eb, 0);
                            boost(eb, 0);
                        }

                        // Schedule a timer to claim all minings
                        var claimId = vertx.setPeriodic(getDelay(config.getDurationInMinutes()), (id) -> claimMining(eb, id));
                        log.debug("Registered timer with id: {}", claimId);

                        // Schedule a timer to claim all tasks
                        var claimTasksId = vertx.setPeriodic(getDelay(config.getTasksDurationInMinutes()), (id) -> claimTasks(eb, id));
                        log.debug("Registered timer with id: {}", claimTasksId);

                        // Schedule a timer to watch ads
                        var watchAdsId = vertx.setPeriodic(getDelay(config.getAdsDurationInMinutes()), (id) -> watchAds(eb, id));
                        log.debug("Registered timer with id: {}", watchAdsId);

                        // Schedule a timer to boost
                        var boostId = vertx.setPeriodic(getDelay(config.getBoostDurationInMinutes()), (id) -> boost(eb, id));
                        log.debug("Registered timer with id: {}", boostId);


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

    private void claimTasks(EventBus eb, long id) {
        log.info("Claim tasks all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim tasks event for profile: {}", profile.getId());
            eb.send(Event.CLAIM_TASKS, profile.getId());
        });
    }

    private void watchAds(EventBus eb, long id) {
        log.info("Watch ads all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send watch ads event for profile: {}", profile.getId());
            eb.send(Event.WATCH_ADS, profile.getId());
        });
    }

    private void boost(EventBus eb, long id) {
        log.info("Boost all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send boost event for profile: {}", profile.getId());
            eb.send(Event.BOOST, profile.getId());
        });
    }

}
