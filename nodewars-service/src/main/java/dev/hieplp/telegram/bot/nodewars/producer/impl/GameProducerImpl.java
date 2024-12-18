package dev.hieplp.telegram.bot.nodewars.producer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.nodewars.common.enums.EventEnum;
import dev.hieplp.telegram.bot.nodewars.common.model.Config;
import dev.hieplp.telegram.bot.nodewars.producer.GameProducer;
import dev.hieplp.telegram.bot.nodewars.service.ProfileService;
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
        scheduleCheckin(eb);
        scheduleClaim(eb);
        scheduleClaimTasks(eb);
        scheduleClaimGames(eb);
        log.info("Initialized game-producer");
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Checkin
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void scheduleCheckin(EventBus eb) {
        if (config.getCheckinDuration() <= 0) {
            log.info("Checkin is disabled");
            return;
        }

        //
        checkinAll(eb);

        // Schedule checkin
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(config.getCheckinDuration()), id -> checkinAll(eb));
        log.info("Scheduled checkin with id: {}", schedulerId);
    }

    private void checkinAll(EventBus eb) {
        log.info("Handle checkin for {} profiles", profileService.size());
        profileService.getAll().forEach(profile -> {
            log.info("Handle checkin for profile: {}", profile.getId());
            eb.publish(EventEnum.CHECKIN.getName(), profile.getId());
        });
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
    // ~~ Claim tasks
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void scheduleClaimTasks(EventBus eb) {
        if (config.getClaimTasksDuration() <= 0) {
            log.info("Claim tasks is disabled");
            return;
        }

        //
        // claimTasksAll(eb);

        // Schedule claim tasks
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(config.getClaimTasksDuration()), id -> claimTasksAll(eb));
        log.info("Scheduled claim tasks with id: {}", schedulerId);
    }

    private void claimTasksAll(EventBus eb) {
        log.info("Handle claim tasks for {} profiles", profileService.size());
        profileService.getAll().forEach(profile -> {
            log.info("Handle claim tasks for profile: {}", profile.getId());
            eb.publish(EventEnum.CLAIM_TASKS.getName(), profile.getId());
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
