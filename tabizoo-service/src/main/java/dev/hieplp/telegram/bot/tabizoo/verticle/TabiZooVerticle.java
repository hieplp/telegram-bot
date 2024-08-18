package dev.hieplp.telegram.bot.tabizoo.verticle;


import dev.hieplp.telegram.bot.common.verticle.WorkerVerticle;
import dev.hieplp.telegram.bot.tabizoo.config.Config;
import dev.hieplp.telegram.bot.tabizoo.config.Event;
import dev.hieplp.telegram.bot.tabizoo.config.Profile;
import dev.hieplp.telegram.bot.tabizoo.handler.impl.TabiZooHandlerImpl;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.eventbus.EventBus;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class TabiZooVerticle extends WorkerVerticle<Config> {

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

        final var handler = new TabiZooHandlerImpl(vertx);

        eb.consumer(Event.REGISTER, handler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", Event.REGISTER);

        eb.consumer(Event.CLAIM_FARM, handler::handleClaimFarm);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_FARM);


        eb.consumer(Event.CLAIM_CHECKIN, handler::handleClaimCheckin);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_CHECKIN);

        eb.consumer(Event.UPGRADE_FARM, handler::handleUpgradeFarm);
        log.debug("Registered consumer for event: {} successfully", Event.UPGRADE_FARM);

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
                            upgradeFarm(eb, 0);
                        }

                        // Schedule a timer to claim all farms
                        var claimFarmId = vertx.setPeriodic(getDelay(config.getDurationInMinutes()), (id) -> claimFarm(eb, id));
                        log.debug("Registered timer with id: {}", claimFarmId);

                        // Schedule a timer to claim all checkins
                        var claimCheckinId = vertx.setPeriodic(getDelay(config.getDurationInMinutes()), (id) -> claimCheckin(eb, id));
                        log.debug("Registered timer with id: {}", claimCheckinId);

                        // Schedule a timer to upgrade all farms
                        var upgradeFarmId = vertx.setPeriodic(getDelay(config.getDurationInMinutes()), (id) -> upgradeFarm(eb, id));
                        log.debug("Registered timer with id: {}", upgradeFarmId);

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

    public void upgradeFarm(EventBus eb, long id) {
        log.info("Upgrade farm all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send upgrade farm event for profile: {}", profile.getId());
            eb.send(Event.UPGRADE_FARM, profile.getId());
        });
    }
}
