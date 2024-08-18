package dev.hieplp.telegram.bot.taman.verticle;


import dev.hieplp.telegram.bot.common.verticle.WorkerVerticle;
import dev.hieplp.telegram.bot.taman.config.Config;
import dev.hieplp.telegram.bot.taman.config.Event;
import dev.hieplp.telegram.bot.taman.config.Profile;
import dev.hieplp.telegram.bot.taman.handler.impl.TamanHandlerImpl;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.eventbus.EventBus;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class TamanVerticle extends WorkerVerticle<Config> {

    public static Map<String, Profile> PROFILES = new ConcurrentHashMap<>();

    @Override
    public void start(Promise<Void> startPromise) throws Exception {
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

        final var handler = new TamanHandlerImpl(vertx);

        eb.consumer(Event.REGISTER, handler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", Event.REGISTER);

        eb.consumer(Event.CLAIM_FARM, handler::handleClaimFarm);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_FARM);

        eb.consumer(Event.CLAIM_TASKS, handler::handleClaimTasks);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_TASKS);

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
                            claimFarm(eb, 0);
                            claimTasks(eb, 0);
                        }

                        // Schedule a timer to claim all farms
                        var claimFarmId = vertx.setPeriodic(getDelay(config.getDurationInMinutes()), (id) -> claimFarm(eb, id));
                        log.debug("Registered timer with id: {}", claimFarmId);

                        // Schedule a timer to claim all tasks
                        var claimTasksId = vertx.setPeriodic(getDelay(config.getTasksDurationInMinutes()), (id) -> claimTasks(eb, id));
                        log.debug("Registered timer with id: {}", claimTasksId);

                        promise.complete();
                    })
                    .onFailure(throwable -> {
                        log.error("Register profiles failed", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    public void claimFarm(EventBus eb, long id) {
        log.info("Claim farm all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim farm event for profile: {}", profile.getId());
            eb.send(Event.CLAIM_FARM, profile.getId());
        });
    }

    public void claimTasks(EventBus eb, long id) {
        log.info("Claim tasks all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim tasks event for profile: {}", profile.getId());
            eb.send(Event.CLAIM_TASKS, profile.getId());
        });
    }
}
