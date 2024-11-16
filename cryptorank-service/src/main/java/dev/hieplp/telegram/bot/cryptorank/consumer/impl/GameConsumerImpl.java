package dev.hieplp.telegram.bot.cryptorank.consumer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.consumer.AbstractConsumer;
import dev.hieplp.telegram.bot.cryptorank.common.enums.EventEnum;
import dev.hieplp.telegram.bot.cryptorank.consumer.GameConsumer;
import dev.hieplp.telegram.bot.cryptorank.handler.GameHandler;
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

        eb.consumer(EventEnum.CLAIM.getName(), handler::claim);
        log.debug("Registered consumer for event: {}", EventEnum.CLAIM.getName());

        eb.consumer(EventEnum.CLAIM_TASKS.getName(), handler::claimTasks);
        log.debug("Registered consumer for event: {}", EventEnum.CLAIM_TASKS.getName());

        log.info("Initialized game-consumer");
    }
}
