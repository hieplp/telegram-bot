package dev.hieplp.telegram.bot.pitchtalk.config.module;

import com.google.inject.AbstractModule;
import com.google.inject.Scopes;
import dev.hieplp.telegram.bot.common.consumer.ApiConsumer;
import dev.hieplp.telegram.bot.common.consumer.impl.ApiConsumerImpl;
import dev.hieplp.telegram.bot.pitchtalk.consumer.Consumer;
import dev.hieplp.telegram.bot.pitchtalk.consumer.GameConsumer;
import dev.hieplp.telegram.bot.pitchtalk.consumer.ProfileConsumer;
import dev.hieplp.telegram.bot.pitchtalk.consumer.impl.ConsumerImpl;
import dev.hieplp.telegram.bot.pitchtalk.consumer.impl.GameConsumerImpl;
import dev.hieplp.telegram.bot.pitchtalk.consumer.impl.ProfileConsumerImpl;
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
