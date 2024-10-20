package dev.hieplp.telegram.bot.frogfarm.producer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.frogfarm.common.enums.EventEnum;
import dev.hieplp.telegram.bot.frogfarm.common.model.Config;
import dev.hieplp.telegram.bot.frogfarm.producer.GameProducer;
import dev.hieplp.telegram.bot.frogfarm.service.ProfileService;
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
        scheduleClaimReward(eb);
        scheduleTasks(eb);
        log.info("Initialized game-producer");
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Claim reward
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void scheduleClaimReward(EventBus eb) {
        if (config.getRewardDuration() <= 0) {
            log.info("Claim reward is disabled");
            return;
        }

        //
        claimRewardAll(eb);

        // Schedule claim reward
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(config.getRewardDuration()), id -> claimRewardAll(eb));
    }

    private void claimRewardAll(EventBus eb) {
        log.info("Handle claim reward for {} profiles", profileService.size());
        profileService.getAll().forEach(profile -> {
            log.info("Handle claim reward for profile: {}", profile.getId());
            eb.publish(EventEnum.REWARD.getName(), profile.getId());
        });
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
