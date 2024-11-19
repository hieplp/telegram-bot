package dev.hieplp.telegram.bot.toma.producer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.toma.common.enums.EventEnum;
import dev.hieplp.telegram.bot.toma.common.model.Config;
import dev.hieplp.telegram.bot.toma.producer.GameProducer;
import dev.hieplp.telegram.bot.toma.service.ProfileService;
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
        scheduleClaim(eb);
        scheduleClaimCheckin(eb);
        scheduleClaimGames(eb);
        log.info("Initialized game-producer");
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Claim
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void scheduleClaim(EventBus eb) {
        if (config.getClaimDuration() <= 0) {
            log.info("Claim is disabled");
            return;
        }

        //
        claimAll(eb);

        // Schedule claim
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(config.getClaimDuration()), id -> claimAll(eb));
        log.info("Scheduled claim with id: {}", schedulerId);
    }

    private void claimAll(EventBus eb) {
        log.info("Handle claim for {} profiles", profileService.size());
        profileService.getAll().forEach(profile -> {
            log.info("Handle claim for profile: {}", profile.getId());
            eb.publish(EventEnum.CLAIM.getName(), profile.getId());
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Claim checkin
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void scheduleClaimCheckin(EventBus eb) {
        if (config.getClaimCheckinDuration() <= 0) {
            log.info("Claim checkin is disabled");
            return;
        }

        //
        claimCheckinAll(eb);

        // Schedule claim checkin
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(config.getClaimCheckinDuration()), id -> claimCheckinAll(eb));
        log.info("Scheduled claim checkin with id: {}", schedulerId);
    }

    private void claimCheckinAll(EventBus eb) {
        log.info("Handle claim checkin for {} profiles", profileService.size());
        profileService.getAll().forEach(profile -> {
            log.info("Handle claim checkin for profile: {}", profile.getId());
            eb.publish(EventEnum.CLAIM_CHECKIN.getName(), profile.getId());
        });
    }


    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Claim games
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void scheduleClaimGames(EventBus eb) {

        //
        var gameConfig = config.getGameConfig();

        if (gameConfig.getClaimDuration() <= 0) {
            log.info("Claim games is disabled");
            return;
        }

        //
        // claimGamesAll(eb);

        // Schedule claim games
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(gameConfig.getClaimDuration()), id -> claimGamesAll(eb));
        log.info("Scheduled claim games with id: {}", schedulerId);
    }

    private void claimGamesAll(EventBus eb) {
        log.info("Handle claim games for {} profiles", profileService.size());
        profileService.getAll().forEach(profile -> {
            log.info("Handle claim games for profile: {}", profile.getId());
            eb.publish(EventEnum.CLAIM_GAMES.getName(), profile.getId());
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

}
