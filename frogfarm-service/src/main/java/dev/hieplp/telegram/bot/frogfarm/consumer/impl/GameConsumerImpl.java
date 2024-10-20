package dev.hieplp.telegram.bot.frogfarm.consumer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.consumer.AbstractConsumer;
import dev.hieplp.telegram.bot.frogfarm.common.enums.EventEnum;
import dev.hieplp.telegram.bot.frogfarm.consumer.GameConsumer;
import dev.hieplp.telegram.bot.frogfarm.handler.GameHandler;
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

        eb.consumer(EventEnum.CHECK_IN.getName(), handler::checkIn);
        log.debug("Registered consumer for event: {}", EventEnum.CHECK_IN.getName());

        eb.consumer(EventEnum.REWARD.getName(), handler::claimReward);
        log.debug("Registered consumer for event: {}", EventEnum.REWARD.getName());

        eb.consumer(EventEnum.TASKS.getName(), handler::tasks);
        log.debug("Registered consumer for event: {}", EventEnum.TASKS.getName());

        log.info("Initialized game-consumer");
    }
}
