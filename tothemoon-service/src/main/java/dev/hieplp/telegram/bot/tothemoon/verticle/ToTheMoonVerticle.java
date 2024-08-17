package dev.hieplp.telegram.bot.tothemoon.verticle;


import dev.hieplp.telegram.bot.common.verticle.WorkerVerticle;
import dev.hieplp.telegram.bot.tothemoon.config.Config;
import dev.hieplp.telegram.bot.tothemoon.config.Event;
import dev.hieplp.telegram.bot.tothemoon.config.Profile;
import dev.hieplp.telegram.bot.tothemoon.handler.impl.ToTheMoonHandlerImpl;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.eventbus.EventBus;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class ToTheMoonVerticle extends WorkerVerticle<Config> {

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

        final var handler = new ToTheMoonHandlerImpl(vertx);

        eb.consumer(Event.REGISTER, handler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", Event.REGISTER);

        eb.consumer(Event.CLAIM_FARM, handler::handleClaimFarm);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_FARM);

        eb.consumer(Event.CLAIM_CHECKIN, handler::handleClaimCheckin);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_CHECKIN);

        eb.consumer(Event.CLAIM_PLANET, handler::handleClaimPlanet);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_PLANET);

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
                            claimCheckin(eb, 0);
                            claimPlanet(eb, 0);
                            claimTasks(eb, 0);
                        }

                        // Schedule a timer to claim all farms
                        var claimFarmId = vertx.setPeriodic(getDelay(config.getDurationInMinutes()), (id) -> claimFarm(eb, id));
                        log.debug("Registered timer with id: {}", claimFarmId);

                        // Schedule a timer to claim all checkins
                        var claimCheckinId = vertx.setPeriodic(getDelay(config.getCheckinDurationInMinutes()), (id) -> claimCheckin(eb, id));
                        log.debug("Registered timer with id: {}", claimCheckinId);

                        // Schedule a timer to claim all planets
                        var claimPlanetId = vertx.setPeriodic(getDelay(config.getExploreDurationInMinutes()), (id) -> claimPlanet(eb, id));
                        log.debug("Registered timer with id: {}", claimPlanetId);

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

    public void claimCheckin(EventBus eb, long id) {
        log.info("Claim checkin all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim checkin event for profile: {}", profile.getId());
            eb.send(Event.CLAIM_CHECKIN, profile.getId());
        });
    }

    public void claimPlanet(EventBus eb, long id) {
        log.info("Claim planet all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim planet event for profile: {}", profile.getId());
            eb.send(Event.CLAIM_PLANET, profile.getId());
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
