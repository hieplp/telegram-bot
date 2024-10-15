package dev.hieplp.telegram.bot.pitchtalk.producer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.pitchtalk.common.enums.EventEnum;
import dev.hieplp.telegram.bot.pitchtalk.common.model.Config;
import dev.hieplp.telegram.bot.pitchtalk.producer.GameProducer;
import dev.hieplp.telegram.bot.pitchtalk.service.ProfileService;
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
        scheduleFarm(eb);
        scheduleTasks(eb);
        log.info("Initialized game-producer");
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Farm
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void scheduleFarm(EventBus eb) {
        if (config.getFarmDuration() <= 0) {
            log.info("Farm is disabled");
            return;
        }

        //
        farmAll(eb);

        // Schedule farm
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(config.getFarmDuration()), id -> farmAll(eb));
        log.info("Scheduled farm with id: {}", schedulerId);
    }

    private void farmAll(EventBus eb) {
        log.info("Handle farm for {} profiles", profileService.size());
        profileService.getAll().forEach(profile -> {
            log.info("Handle farm for profile: {}", profile.getId());
            eb.publish(EventEnum.FARM.getName(), profile.getId());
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
