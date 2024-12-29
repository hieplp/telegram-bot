package dev.hieplp.telegram.bot.etherdrop.producer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.etherdrop.common.enums.EventEnum;
import dev.hieplp.telegram.bot.etherdrop.common.model.Config;
import dev.hieplp.telegram.bot.etherdrop.producer.GameProducer;
import dev.hieplp.telegram.bot.etherdrop.service.ProfileService;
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
        this.scheduleDailyBonus(eb);
        this.scheduleWelcomeBonus(eb);
        this.scheduleClaimTasks(eb);
        this.schedulePlaceOrders(eb);
        log.info("Initialized game-producer");
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Daily Bonus
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void scheduleDailyBonus(EventBus eb) {
        if (config.getDailyBonusDuration() <= 0) {
            log.info("Daily bonus is disabled");
            return;
        }

        //
        claimDailyBonusAll(eb);

        // Schedule daily bonus
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(config.getDailyBonusDuration()), id -> claimDailyBonusAll(eb));
        log.info("Scheduled daily bonus with id: {}", schedulerId);
    }

    private void claimDailyBonusAll(EventBus eb) {
        log.info("Handle daily bonus for {} profiles", profileService.size());
        profileService.getAll().forEach(profile -> {
            log.info("Handle daily bonus for profile: {}", profile.getId());
            eb.publish(EventEnum.CLAIM_DAILY_BONUS.getName(), profile.getId());
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Welcome Bonus
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void scheduleWelcomeBonus(EventBus eb) {
        if (config.getWelcomeBonusDuration() <= 0) {
            log.info("Welcome bonus is disabled");
            return;
        }

        //
        claimWelcomeBonusAll(eb);

        // Schedule welcome bonus
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(config.getWelcomeBonusDuration()), id -> claimWelcomeBonusAll(eb));
        log.info("Scheduled welcome bonus with id: {}", schedulerId);
    }

    private void claimWelcomeBonusAll(EventBus eb) {
        log.info("Handle welcome bonus for {} profiles", profileService.size());
        profileService.getAll().forEach(profile -> {
            log.info("Handle welcome bonus for profile: {}", profile.getId());
            eb.publish(EventEnum.CLAIM_WELCOME_BONUS.getName(), profile.getId());
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Tasks
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void scheduleClaimTasks(EventBus eb) {
        if (config.getTasksDuration() <= 0) {
            log.info("Claim tasks is disabled");
            return;
        }

        //
        claimTasksAll(eb);

        // Schedule claim tasks
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(config.getTasksDuration()), id -> claimTasksAll(eb));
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
    // ~~ Place Orders
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void schedulePlaceOrders(EventBus eb) {
        //
        var placeOrderConfig = config.getPlaceOrderConfig();

        // Check if place orders is disabled
        if (placeOrderConfig.getDuration() <= 0) {
            log.info("Place orders is disabled");
            return;
        }

        //
        placeOrdersAll(eb);

        // Schedule place orders
        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(placeOrderConfig.getDuration()), id -> placeOrdersAll(eb));
    }

    private void placeOrdersAll(EventBus eb) {
        log.info("Handle place orders for {} profiles", profileService.size());
        profileService.getAll().forEach(profile -> {
            log.info("Handle place orders for profile: {}", profile.getId());
            eb.publish(EventEnum.PLACE_ORDERS.getName(), profile.getId());
        });
    }

}
