package dev.hieplp.telegram.bot.yescoin.consumer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.consumer.AbstractConsumer;
import dev.hieplp.telegram.bot.yescoin.common.enums.EventEnum;
import dev.hieplp.telegram.bot.yescoin.consumer.GameConsumer;
import dev.hieplp.telegram.bot.yescoin.handler.GameHandler;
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

        eb.consumer(EventEnum.CLAIM_OFFLINE.getName(), handler::claimOffline);
        log.debug("Registered consumer for event: {}", EventEnum.CLAIM_OFFLINE.getName());

        eb.consumer(EventEnum.CLAIM_COINS.getName(), handler::claimCoins);
        log.debug("Registered consumer for event: {}", EventEnum.CLAIM_COINS.getName());

        log.info("Initialized game-consumer");
    }
}
