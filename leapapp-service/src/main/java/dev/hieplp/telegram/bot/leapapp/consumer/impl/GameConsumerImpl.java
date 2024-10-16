package dev.hieplp.telegram.bot.leapapp.consumer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.consumer.AbstractConsumer;
import dev.hieplp.telegram.bot.leapapp.common.enums.EventEnum;
import dev.hieplp.telegram.bot.leapapp.consumer.GameConsumer;
import dev.hieplp.telegram.bot.leapapp.handler.GameHandler;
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
        log.debug("Registered consumer for event: {}", EventEnum.REGISTER.getName());

        eb.consumer(EventEnum.HOUR_REWARD.getName(), handler::claimHourlyReward);
        log.debug("Registered consumer for event: {}", EventEnum.HOUR_REWARD.getName());

        eb.consumer(EventEnum.PLAY_GAMES.getName(), handler::playGames);
        log.debug("Registered consumer for event: {}", EventEnum.PLAY_GAMES.getName());

        eb.consumer(EventEnum.TASKS.getName(), handler::tasks);
        log.debug("Registered consumer for event: {}", EventEnum.TASKS.getName());

        log.info("Initialized game-consumer");
    }
}
