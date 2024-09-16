package dev.hieplp.telegram.bot.major.verticle;


import dev.hieplp.telegram.bot.common.util.VerticleUtil;
import dev.hieplp.telegram.bot.common.verticle.WorkerVerticle;
import dev.hieplp.telegram.bot.major.config.Config;
import dev.hieplp.telegram.bot.major.config.Event;
import dev.hieplp.telegram.bot.major.config.Profile;
import dev.hieplp.telegram.bot.major.handler.impl.MajorHandlerImpl;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.eventbus.EventBus;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static dev.hieplp.telegram.bot.common.util.VerticleUtil.EVENT_REGISTER;

@Slf4j
public class MajorVerticle extends WorkerVerticle<Config> {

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

        final var handler = new MajorHandlerImpl(vertx);

        eb.consumer(EVENT_REGISTER, handler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", EVENT_REGISTER);

        eb.consumer(Event.CLAIM_CHECKIN, handler::handleClaimCheckin);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_CHECKIN);

        eb.consumer(Event.CLAIM_TASKS, handler::handleClaimTasks);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_TASKS);

        eb.consumer(Event.HOLD_COIN, handler::handleHoldCoin);
        log.debug("Registered consumer for event: {} successfully", Event.HOLD_COIN);

        eb.consumer(Event.SPIN_ROULETTE, handler::handleSpinRoulette);
        log.debug("Registered consumer for event: {} successfully", Event.SPIN_ROULETTE);

        eb.consumer(Event.SWIPE_COIN, handler::handleSwipeCoin);
        log.debug("Registered consumer for event: {} successfully", Event.SWIPE_COIN);

        eb.consumer(Event.PUZZLE_DUROV, handler::handlePuzzleDurov);
        log.debug("Registered consumer for event: {} successfully", Event.PUZZLE_DUROV);

        // Publish web server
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

                        // Schedule a timer to claim all checkins
                        if (config.getCheckinDurationInMinutes() > 0) {
                            var claimCheckinId = vertx.setPeriodic(getDelay(config.getCheckinDurationInMinutes()), (id) -> claimCheckin(eb, id));
                            log.debug("Registered timer with id: {}", claimCheckinId);
                        }

                        // Schedule a timer to claim all tasks
                        if (config.getTasksDurationInMinutes() > 0) {
                            var claimTasksId = vertx.setPeriodic(getDelay(config.getTasksDurationInMinutes()), (id) -> claimTasks(eb, id));
                            log.debug("Registered timer with id: {}", claimTasksId);
                        }

                        // Schedule a timer to hold coin
                        if (config.getHoldCoinDurationInMinutes() > 0) {
                            var holdCoinId = vertx.setPeriodic(getDelay(config.getHoldCoinDurationInMinutes()), (id) -> holdCoin(eb, id));
                            log.debug("Registered timer with id: {}", holdCoinId);
                        }

                        // Schedule a timer to spin roulette
                        if (config.getSpinRouletteDurationInMinutes() > 0) {
                            var spinRouletteId = vertx.setPeriodic(getDelay(config.getSpinRouletteDurationInMinutes()), (id) -> spinRoulette(eb, id));
                            log.debug("Registered timer with id: {}", spinRouletteId);
                        }

                        // Schedule a timer to swipe coin
                        if (config.getSwipeCoinDurationInMinutes() > 0) {
                            var swipeCoinId = vertx.setPeriodic(getDelay(config.getSwipeCoinDurationInMinutes()), (id) -> swipeCoin(eb, id));
                            log.debug("Registered timer with id: {}", swipeCoinId);
                        }

                        // Schedule a timer to puzzle durov
                        if (config.getPuzzleDurovDurationInMinutes() > 0) {
                            var puzzleDurovId = vertx.setPeriodic(getDelay(config.getPuzzleDurovDurationInMinutes()), (id) -> puzzleDurov(eb, id));
                            log.debug("Registered timer with id: {}", puzzleDurovId);
                        }

                        promise.complete();
                    })
                    .onFailure(throwable -> {
                        log.error("Register profiles failed", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    private void claimCheckin(EventBus eb, long id) {
        log.info("Claim checkin all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim checkin event for profile: {}", profile.getId());
            eb.send(Event.CLAIM_CHECKIN, profile.getId());
        });
    }

    private void claimTasks(EventBus eb, long id) {
        log.info("Claim tasks all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim tasks event for profile: {}", profile.getId());
            eb.send(Event.CLAIM_TASKS, profile.getId());
        });
    }

    private void holdCoin(EventBus eb, long id) {
        log.info("Hold coin all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send hold coin event for profile: {}", profile.getId());
            eb.send(Event.HOLD_COIN, profile.getId());
        });
    }

    private void spinRoulette(EventBus eb, long id) {
        log.info("Spin roulette all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send spin roulette event for profile: {}", profile.getId());
            eb.send(Event.SPIN_ROULETTE, profile.getId());
        });
    }

    private void swipeCoin(EventBus eb, long id) {
        log.info("Swipe coin all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send swipe coin event for profile: {}", profile.getId());
            eb.send(Event.SWIPE_COIN, profile.getId());
        });
    }

    private void puzzleDurov(EventBus eb, long id) {
        log.info("Puzzle durov all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send puzzle durov event for profile: {}", profile.getId());
            eb.send(Event.PUZZLE_DUROV, profile.getId());
        });
    }
}
