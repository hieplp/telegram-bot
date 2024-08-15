package dev.hieplp.telegram.bot.banana.verticle;


import dev.hieplp.telegram.bot.banana.config.Config;
import dev.hieplp.telegram.bot.banana.config.Event;
import dev.hieplp.telegram.bot.banana.config.Profile;
import dev.hieplp.telegram.bot.banana.handler.impl.BananaHandlerImpl;
import dev.hieplp.telegram.bot.common.verticle.WorkerVerticle;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.eventbus.EventBus;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class BananaVerticle extends WorkerVerticle<Config> {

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

        final var handler = new BananaHandlerImpl(vertx);

        eb.<List<Profile>>consumer(Event.REGISTER)
                .handler(handler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", Event.REGISTER);

        eb.<String>consumer(Event.CLAIM_CLICK)
                .handler(handler::handleClaimClicks);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_CLICK);

        eb.<String>consumer(Event.CLAIM_LOTTERY)
                .handler(handler::handleClaimLottery);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM_LOTTERY);

        eb.<String>consumer(Event.SWAP_BANANA)
                .handler(handler::handleSwapBanana);
        log.debug("Registered consumer for event: {} successfully", Event.SWAP_BANANA);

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
                            claimClicks(eb, 0);
                            claimLottery(eb, 0);
                            swapBanana(eb, 0);
                        }

                        // Schedule a timer to claim all clicks
                        var claimClicksId = vertx.setPeriodic(getDelay(config.getClicksDurationInMinutes()), (id) -> claimClicks(eb, id));
                        log.debug("Registered timer with id: {}", claimClicksId);

                        // Schedule a timer to claim all lottery
                        var claimLotteryId = vertx.setPeriodic(getDelay(config.getLotteryDurationInMinutes()), (id) -> claimLottery(eb, id));
                        log.debug("Registered timer with id: {}", claimLotteryId);

                        // Schedule a timer to swap all bananas
                        var swapBananaId = vertx.setPeriodic(getDelay(config.getSwapDurationInMinutes()), (id) -> swapBanana(eb, id));
                        log.debug("Registered timer with id: {}", swapBananaId);

                        promise.complete();
                    })
                    .onFailure(throwable -> {
                        log.error("Register profiles failed", throwable);
                        promise.fail(throwable);
                    });
        });
    }

    private void claimClicks(EventBus eb, long id) {
        log.info("Claim clicks all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim clicks event for profile: {}", profile.getId());
            eb.send(Event.CLAIM_CLICK, profile.getId());
        });
    }

    private void claimLottery(EventBus eb, long id) {
        log.info("Claim lottery all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send claim lottery event for profile: {}", profile.getId());
            eb.send(Event.CLAIM_LOTTERY, profile.getId());
        });
    }

    private void swapBanana(EventBus eb, long id) {
        log.info("Swap banana all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send swap banana event for profile: {}", profile.getId());
            eb.send(Event.SWAP_BANANA, profile.getId());
        });
    }
}
