package dev.hieplp.telegram.bot.uxuy.producer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.uxuy.common.enums.EventEnum;
import dev.hieplp.telegram.bot.uxuy.common.model.Config;
import dev.hieplp.telegram.bot.uxuy.producer.GameProducer;
import dev.hieplp.telegram.bot.uxuy.service.ProfileService;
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
        this.scheduleFarming(eb);
        this.scheduleTasks(eb);
        log.info("Initialized game-producer");
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Farming
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void scheduleFarming(EventBus eb) {
        if (config.getFarmingDuration() <= 0) {
            log.info("Farming is disabled");
            return;
        }

        //
        claimFarmingAll(eb);

        // Schedule farming
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(config.getFarmingDuration()), id -> claimFarmingAll(eb));
        log.info("Scheduled farming with id: {}", schedulerId);
    }

    private void claimFarmingAll(EventBus eb) {
        log.info("Handle farming for {} profiles", profileService.size());
        profileService.getAll().forEach(profile -> {
            log.info("Handle farming for profile: {}", profile.getId());
            eb.publish(EventEnum.CLAIM_FARMING.getName(), profile.getId());
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Tasks
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void scheduleTasks(EventBus eb) {
        if (config.getTasksDuration() <= 0) {
            log.info("Tasks is disabled");
            return;
        }

        //
        claimTasksAll(eb);

        // Schedule tasks
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(config.getTasksDuration()), id -> claimTasksAll(eb));
        log.info("Scheduled tasks with id: {}", schedulerId);
    }

    private void claimTasksAll(EventBus eb) {
        log.info("Handle tasks for {} profiles", profileService.size());
        profileService.getAll().forEach(profile -> {
            log.info("Handle tasks for profile: {}", profile.getId());
            eb.publish(EventEnum.CLAIM_TASKS.getName(), profile.getId());
        });
    }

}
