package dev.hieplp.telegram.bot.uxuy.consumer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.uxuy.common.enums.EventEnum;
import dev.hieplp.telegram.bot.uxuy.consumer.ProfileConsumer;
import dev.hieplp.telegram.bot.uxuy.handler.ProfileHandler;
import io.vertx.core.eventbus.EventBus;
import io.vertx.ext.web.RoutingContext;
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

        eb.consumer(EventEnum.UPDATE_PROFILE.getName(), handler::update);
        log.debug("Registered consumer for event: {}", EventEnum.UPDATE_PROFILE.getName());

        log.info("Initialized profile-consumer");
    }
}
