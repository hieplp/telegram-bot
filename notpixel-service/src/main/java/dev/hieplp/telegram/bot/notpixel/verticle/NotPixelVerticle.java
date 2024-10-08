package dev.hieplp.telegram.bot.notpixel.verticle;

import dev.hieplp.telegram.bot.common.util.VerticleUtil;
import dev.hieplp.telegram.bot.common.verticle.WorkerVerticle;
import dev.hieplp.telegram.bot.notpixel.config.Config;
import dev.hieplp.telegram.bot.notpixel.config.Event;
import dev.hieplp.telegram.bot.notpixel.config.Profile;
import dev.hieplp.telegram.bot.notpixel.handle.impl.NotPixelHandlerImpl;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.eventbus.EventBus;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static dev.hieplp.telegram.bot.common.util.VerticleUtil.EVENT_REGISTER;

@Slf4j
public class NotPixelVerticle extends WorkerVerticle<Config> {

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

        final var handler = new NotPixelHandlerImpl(vertx);

        eb.consumer(EVENT_REGISTER, handler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", EVENT_REGISTER);

        eb.consumer(Event.CLAIM_TASKS, handler::handleClaimTasks);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_TASKS);

        eb.consumer(Event.CLAIM, handler::handleClaim);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM);

        eb.consumer(Event.MINE, handler::handleMine);
        log.debug("Registered consumer for event: {} successfully", Event.MINE);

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

                        // Schedule a timer to mine all profiles
                        if (config.getMineDurationInMinutes() > 0) {
                            this.mineAll(eb, 0);
                            var mineId = vertx.setPeriodic(getDelay(config.getMineDurationInMinutes()), (id) -> mineAll(eb, id));
                            log.debug("Registered timer with id: {}", mineId);
                        }

                        // Schedule a timer to claim all profiles
                        if (config.getClaimDurationInMinutes() > 0) {
                            //
//                            claimAll(eb, 0);

                            var claimId = vertx.setPeriodic(getDelay(config.getClaimDurationInMinutes()), (id) -> claimAll(eb, id));
                            log.debug("Registered timer with id: {}", claimId);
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

    private void claimAll(EventBus eb, long id) {
        log.info("Claim all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim event for profile: {}", profile.getId());
            eb.send(Event.CLAIM, profile.getId());
        });
    }

    private void claimTasksAll(EventBus eb, long id) {
        log.info("Claim tasks all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim tasks event for profile: {}", profile.getId());
            eb.send(Event.CLAIM_TASKS, profile.getId());
        });
    }

    private void mineAll(EventBus eb, long id) {
        log.info("Mine all profiles with id: {} with total profiles: {}", id, PROFILES.size());
        PROFILES.values().forEach(profile -> {
            log.debug("Send mine event for profile: {}", profile.getId());
            eb.send(Event.MINE, profile.getId());
        });
    }
}
