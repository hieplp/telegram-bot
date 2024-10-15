package dev.hieplp.telegram.bot.pitchtalk.config.module;

import com.google.inject.AbstractModule;
import com.google.inject.Scopes;
import dev.hieplp.telegram.bot.pitchtalk.handler.GameHandler;
import dev.hieplp.telegram.bot.pitchtalk.handler.ProfileHandler;
import dev.hieplp.telegram.bot.pitchtalk.handler.impl.GameHandlerImpl;
import dev.hieplp.telegram.bot.pitchtalk.handler.impl.ProfileHandlerImpl;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class HandlerModule extends AbstractModule {
    @Override
    protected void configure() {
        log.info("Configuring HandlerModule...");

        bind(ProfileHandler.class).to(ProfileHandlerImpl.class).in(Scopes.SINGLETON);
        bind(GameHandler.class).to(GameHandlerImpl.class).in(Scopes.SINGLETON);

        log.info("Configured HandlerModule successfully");
    }
}
