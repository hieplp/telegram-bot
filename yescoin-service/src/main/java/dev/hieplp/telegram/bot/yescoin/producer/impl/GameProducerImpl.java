package dev.hieplp.telegram.bot.yescoin.producer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.yescoin.common.enums.EventEnum;
import dev.hieplp.telegram.bot.yescoin.common.model.Config;
import dev.hieplp.telegram.bot.yescoin.producer.GameProducer;
import dev.hieplp.telegram.bot.yescoin.service.ProfileService;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.EventBus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor(onConstructor = @__({@Inject}))
public class GameProducerImpl implements GameProducer {

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Private fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final Config config;

    private final ProfileService profileService;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Methods
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void init(EventBus eb) {
        log.info("Initializing game-producer...");
        this.scheduleClaimOffline(eb);
        this.scheduleClaimCoins(eb);
        log.info("Initialized game-producer");
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Claim Offline
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void scheduleClaimOffline(EventBus eb) {
        if (config.getClaimOfflineDuration() <= 0) {
            log.info("Claim offline is disabled");
            return;
        }

        //
        claimOfflineAll(eb);

        // Schedule claim offline
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(config.getClaimOfflineDuration()), id -> claimOfflineAll(eb));
        log.info("Scheduled claim offline with id: {}", schedulerId);
    }

    private void claimOfflineAll(EventBus eb) {
        log.info("Handle claim offline for {} profiles", profileService.size());
        profileService.getAll().forEach(profile -> {
            log.info("Handle claim offline for profile: {}", profile.getId());
            eb.publish(EventEnum.CLAIM_OFFLINE.getName(), profile.getId());
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Claim Coins
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void scheduleClaimCoins(EventBus eb) {
        var claimCoinsConfig = config.getClaimCoinsConfig();

        if (claimCoinsConfig.getClaimDuration() <= 0) {
            log.info("Claim coins is disabled");
            return;
        }

        //
        claimCoinsAll(eb);

        // Schedule claim coins
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(claimCoinsConfig.getClaimDuration()), id -> claimCoinsAll(eb));
        log.info("Scheduled claim coins with id: {}", schedulerId);
    }

    private void claimCoinsAll(EventBus eb) {
        log.info("Handle claim coins for {} profiles", profileService.size());
        profileService.getAll().forEach(profile -> {
            log.info("Handle claim coins for profile: {}", profile.getId());
            eb.publish(EventEnum.CLAIM_COINS.getName(), profile.getId());
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
}
