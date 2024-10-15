package dev.hieplp.telegram.bot.pitchtalk.config.module;

import com.google.inject.AbstractModule;
import com.google.inject.Scopes;
import dev.hieplp.telegram.bot.pitchtalk.producer.GameProducer;
import dev.hieplp.telegram.bot.pitchtalk.producer.Producer;
import dev.hieplp.telegram.bot.pitchtalk.producer.ProfileProducer;
import dev.hieplp.telegram.bot.pitchtalk.producer.impl.GameProducerImpl;
import dev.hieplp.telegram.bot.pitchtalk.producer.impl.ProducerImpl;
import dev.hieplp.telegram.bot.pitchtalk.producer.impl.ProfileProducerImpl;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ProducerModule extends AbstractModule {
    @Override
    protected void configure() {
        log.info("Configuring ProducerModule...");

        bind(Producer.class).to(ProducerImpl.class).in(Scopes.SINGLETON);
        bind(ProfileProducer.class).to(ProfileProducerImpl.class).in(Scopes.SINGLETON);
        bind(GameProducer.class).to(GameProducerImpl.class).in(Scopes.SINGLETON);

        log.info("Configured ProducerModule successfully");
    }
}
