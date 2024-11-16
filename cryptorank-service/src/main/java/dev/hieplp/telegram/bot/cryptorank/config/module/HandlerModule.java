package dev.hieplp.telegram.bot.cryptorank.config.module;

import com.google.inject.AbstractModule;
import com.google.inject.Scopes;
import dev.hieplp.telegram.bot.cryptorank.handler.GameHandler;
import dev.hieplp.telegram.bot.cryptorank.handler.ProfileHandler;
import dev.hieplp.telegram.bot.cryptorank.handler.impl.GameHandlerImpl;
import dev.hieplp.telegram.bot.cryptorank.handler.impl.ProfileHandlerImpl;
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
