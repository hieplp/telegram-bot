package dev.hieplp.telegram.bot.etherdrop.consumer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.consumer.AbstractConsumer;
import dev.hieplp.telegram.bot.etherdrop.common.enums.EventEnum;
import dev.hieplp.telegram.bot.etherdrop.consumer.GameConsumer;
import dev.hieplp.telegram.bot.etherdrop.handler.GameHandler;
import io.vertx.core.eventbus.EventBus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor(onConstructor = @__({@Inject}))
public class GameConsumerImpl extends AbstractConsumer implements GameConsumer {

    private final GameHandler handler;

    @Override
    public void init(EventBus eb) {
        log.info("Initializing game-consumer...");

        eb.consumer(EventEnum.CLAIM_DAILY_BONUS.getName(), handler::claimDailyBonus);
        log.debug("Registered consumer for event: {}", EventEnum.CLAIM_DAILY_BONUS.getName());

        eb.consumer(EventEnum.CLAIM_WELCOME_BONUS.getName(), handler::claimWelcomeBonus);
        log.debug("Registered consumer for event: {}", EventEnum.CLAIM_WELCOME_BONUS.getName());

        eb.consumer(EventEnum.CLAIM_TASKS.getName(), handler::claimTasks);
        log.debug("Registered consumer for event: {}", EventEnum.CLAIM_TASKS.getName());

        eb.consumer(EventEnum.PLACE_ORDERS.getName(), handler::placeOrders);
        log.debug("Registered consumer for event: {}", EventEnum.PLACE_ORDERS.getName());

        log.info("Initialized game-consumer");
    }
}
