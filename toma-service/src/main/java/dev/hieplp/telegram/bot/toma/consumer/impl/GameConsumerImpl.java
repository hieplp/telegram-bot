package dev.hieplp.telegram.bot.toma.consumer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.consumer.AbstractConsumer;
import dev.hieplp.telegram.bot.toma.common.enums.EventEnum;
import dev.hieplp.telegram.bot.toma.consumer.GameConsumer;
import dev.hieplp.telegram.bot.toma.handler.GameHandler;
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

        eb.consumer(EventEnum.CLAIM_CHECKIN.getName(), handler::claimCheckin);
        log.debug("Registered consumer for event: {}", EventEnum.CLAIM_CHECKIN.getName());

        eb.consumer(EventEnum.CLAIM_GAMES.getName(), handler::claimGames);
        log.debug("Registered consumer for event: {}", EventEnum.CLAIM_GAMES.getName());

        log.info("Initialized game-consumer");
    }
}
