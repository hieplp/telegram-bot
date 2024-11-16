package dev.hieplp.telegram.bot.cryptorank.consumer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.cryptorank.common.enums.EventEnum;
import dev.hieplp.telegram.bot.cryptorank.consumer.ProfileConsumer;
import dev.hieplp.telegram.bot.cryptorank.handler.ProfileHandler;
import io.vertx.core.eventbus.EventBus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor(onConstructor = @__({@Inject}))
public class ProfileConsumerImpl implements ProfileConsumer {

    private final ProfileHandler handler;

    @Override
    public void init(EventBus eb) {
        log.info("Initializing profile-consumer...");

        eb.consumer(EventEnum.REGISTER.getName(), handler::register);
        log.debug("Registered consumer for event: {}", EventEnum.REGISTER.getName());

        log.info("Initialized profile-consumer");
    }
}
