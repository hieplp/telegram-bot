package dev.hieplp.telegram.bot.midas.producer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.midas.common.enums.EventEnum;
import dev.hieplp.telegram.bot.midas.common.model.Config;
import dev.hieplp.telegram.bot.midas.producer.GameProducer;
import dev.hieplp.telegram.bot.midas.service.ProfileService;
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
        schedulePlayGames(eb);
        scheduleClaimTasks(eb);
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
    // ~~ Play Games
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void schedulePlayGames(EventBus eb) {
        if (config.getPlayGamesDuration() <= 0) {
            log.info("Play games is disabled");
            return;
        }

        //
        playGamesAll(eb);

        // Schedule play games
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(config.getPlayGamesDuration()), id -> playGamesAll(eb));
        log.info("Scheduled play games with id: {}", schedulerId);
    }

    private void playGamesAll(EventBus eb) {
        log.info("Handle play games for {} profiles", profileService.size());
        profileService.getAll().forEach(profile -> {
            log.info("Handle play games for profile: {}", profile.getId());
            eb.publish(EventEnum.PLAY_GAMES.getName(), profile.getId());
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
        claimTasksAll(eb);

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
    // ~~
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

}
