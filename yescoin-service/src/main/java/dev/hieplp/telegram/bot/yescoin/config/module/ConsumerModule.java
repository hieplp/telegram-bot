package dev.hieplp.telegram.bot.yescoin.config.module;

import com.google.inject.AbstractModule;
import com.google.inject.Scopes;
import dev.hieplp.telegram.bot.common.consumer.ApiConsumer;
import dev.hieplp.telegram.bot.common.consumer.impl.ApiConsumerImpl;
import dev.hieplp.telegram.bot.yescoin.consumer.Consumer;
import dev.hieplp.telegram.bot.yescoin.consumer.GameConsumer;
import dev.hieplp.telegram.bot.yescoin.consumer.ProfileConsumer;
import dev.hieplp.telegram.bot.yescoin.consumer.impl.ConsumerImpl;
import dev.hieplp.telegram.bot.yescoin.consumer.impl.GameConsumerImpl;
import dev.hieplp.telegram.bot.yescoin.consumer.impl.ProfileConsumerImpl;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ConsumerModule extends AbstractModule {
    @Override
    protected void configure() {
        log.info("Configuring ConsumerModule...");

        bind(Consumer.class).to(ConsumerImpl.class).in(Scopes.SINGLETON);
        bind(ApiConsumer.class).to(ApiConsumerImpl.class).in(Scopes.SINGLETON);
        bind(ProfileConsumer.class).to(ProfileConsumerImpl.class).in(Scopes.SINGLETON);
        bind(GameConsumer.class).to(GameConsumerImpl.class).in(Scopes.SINGLETON);

        log.info("Configured ConsumerModule successfully");
    }
}
