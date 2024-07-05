package dev.hieplp.telegram.bot.pixel.verticle;

import dev.hieplp.telegram.bot.common.verticle.WorkerVerticle;
import dev.hieplp.telegram.bot.pixel.config.Config;
import dev.hieplp.telegram.bot.pixel.config.Event;
import dev.hieplp.telegram.bot.pixel.config.Profile;
import dev.hieplp.telegram.bot.pixel.handle.impl.PixelHandlerImpl;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.eventbus.EventBus;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class PixelVerticle extends WorkerVerticle<Config> {

    public static Map<String, Profile> PROFILES = new ConcurrentHashMap<>();

    public static String COMBO_FILE = "";

    @Override
    public void start(Promise<Void> startPromise) throws Exception {
        log.info("Start Pixel verticle");

        final var config = config().mapTo(Config.class);

        // Load combo file
        COMBO_FILE = config.getComboFile();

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

        final var handler = new PixelHandlerImpl(vertx);

        eb.<List<Profile>>consumer(Event.REGISTER)
                .handler(handler::handleRegister);
        log.debug("Registered consumer for event: {} successfully", Event.REGISTER);

        eb.<String>consumer(Event.CLAIM)
                .handler(handler::handleClaim);
        log.debug("Registered consumer for event: {} successfully", Event.CLAIM);

        eb.<String>consumer(Event.CHECKIN)
                .handler(handler::handleCheckin);
        log.debug("Registered consumer for event: {} successfully", Event.CHECKIN);

        eb.<String>consumer(Event.DAILY_COMBO)
                .handler(handler::handleDailyCombo);
        log.debug("Registered consumer for event: {} successfully", Event.DAILY_COMBO);

        eb.<String>consumer(Event.BUY_PETS)
                .handler(handler::handleBuyPets);
        log.debug("Registered consumer for event: {} successfully", Event.BUY_PETS);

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
                            claimAll(eb, 0);
                            checkinAll(eb, 0);
                            dailyComboAll(eb, 0);
                            dailyBuyPets(eb, 0);
                        }

                        // Schedule a timer to claim all profiles
                        var claimId = vertx.setPeriodic(getDelay(config.getDurationInMinutes()), (id) -> claimAll(eb, id));
                        log.debug("Registered timer with id: {}", claimId);

                        // Schedule a timer to check in all profiles
                        var checkinId = vertx.setPeriodic(getDelay(config.getDailyDurationInMinutes()), (id) -> checkinAll(eb, id));
                        log.debug("Registered timer with id: {}", checkinId);

                        // Schedule a timer to daily combo all profiles
                        var dailyComboId = vertx.setPeriodic(getDelay(config.getComboDurationInMinutes()), (id) -> dailyComboAll(eb, id));
                        log.debug("Registered timer with id: {}", dailyComboId);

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

    private void checkinAll(EventBus eb, long id) {
        log.info("Checkin all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send checkin event for profile: {}", profile.getId());
            eb.send(Event.CHECKIN, profile.getId());
        });
    }

    private void dailyComboAll(EventBus eb, long id) {
        log.info("Daily combo all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send daily combo event for profile: {}", profile.getId());
            eb.send(Event.DAILY_COMBO, profile.getId());
        });
    }

    private void dailyBuyPets(EventBus eb, long id) {
        log.info("Buy pets all profiles with id: {}", id);
        PROFILES.values().forEach(profile -> {
            log.debug("Send buy pets event for profile: {}", profile.getId());
            eb.send(Event.BUY_PETS, profile.getId());
        });
    }
}
