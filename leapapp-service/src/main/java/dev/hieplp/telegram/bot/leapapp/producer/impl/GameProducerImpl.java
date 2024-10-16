package dev.hieplp.telegram.bot.leapapp.producer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.leapapp.common.enums.EventEnum;
import dev.hieplp.telegram.bot.leapapp.common.model.Config;
import dev.hieplp.telegram.bot.leapapp.producer.GameProducer;
import dev.hieplp.telegram.bot.leapapp.service.ProfileService;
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
        scheduleCheckIn(eb);
        scheduleClaimHourlyReward(eb);
        schedulePlayGames(eb);
        scheduleTasks(eb);
        log.info("Initialized game-producer");
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Check-in
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void scheduleCheckIn(EventBus eb) {
        if (config.getCheckInDuration() <= 0) {
            log.info("Check-in is disabled");
            return;
        }

        //
        checkInAll(eb);

        // Schedule check-in
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(config.getCheckInDuration()), id -> checkInAll(eb));
        log.info("Scheduled check-in with id: {}", schedulerId);
    }

    private void checkInAll(EventBus eb) {
        log.info("Handle check-in for {} profiles", profileService.size());
        profileService.getAll().forEach(profile -> {
            log.info("Handle check-in for profile: {}", profile.getId());
            eb.publish(EventEnum.CHECK_IN.getName(), profile.getId());
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Claim hourly reward
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void scheduleClaimHourlyReward(EventBus eb) {
        if (config.getHourlyRewardDuration() <= 0) {
            log.info("Claim hourly reward is disabled");
            return;
        }

        //
        claimHourlyRewardAll(eb);

        // Schedule claim hourly reward
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(config.getHourlyRewardDuration()), id -> claimHourlyRewardAll(eb));
        log.info("Scheduled claim hourly reward with id: {}", schedulerId);
    }

    private void claimHourlyRewardAll(EventBus eb) {
        log.info("Handle claim hourly reward for {} profiles", profileService.size());
        profileService.getAll().forEach(profile -> {
            log.info("Handle claim hourly reward for profile: {}", profile.getId());
            eb.publish(EventEnum.HOUR_REWARD.getName(), profile.getId());
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Play games
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void schedulePlayGames(EventBus eb) {
        if (config.getPlayGameConfig().getPlayGamesDuration() <= 0) {
            log.info("Play games is disabled");
            return;
        }

        //
        playGamesAll(eb);

        // Schedule play games
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(config.getPlayGameConfig().getPlayGamesDuration()), id -> playGamesAll(eb));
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
    // ~~ Tasks
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void scheduleTasks(EventBus eb) {
        if (config.getTasksDuration() <= 0) {
            log.info("Tasks are disabled");
            return;
        }

        //
        tasksAll(eb);

        // Schedule tasks
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(config.getTasksDuration()), id -> tasksAll(eb));
        log.info("Scheduled tasks with id: {}", schedulerId);
    }

    private void tasksAll(EventBus eb) {
        log.info("Handle tasks for {} profiles", profileService.size());
        profileService.getAll().forEach(profile -> {
            log.info("Handle tasks for profile: {}", profile.getId());
            eb.publish(EventEnum.TASKS.getName(), profile.getId());
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

}
