package dev.hieplp.telegram.bot.cryptorank.config.module;

import com.google.inject.AbstractModule;
import com.google.inject.Scopes;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
import dev.hieplp.telegram.bot.cryptorank.service.GameService;
import dev.hieplp.telegram.bot.cryptorank.service.ProfileService;
import dev.hieplp.telegram.bot.cryptorank.service.impl.GameServiceImpl;
import dev.hieplp.telegram.bot.cryptorank.service.impl.ProfileServiceImpl;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ServiceModule extends AbstractModule {
    @Override
    protected void configure() {
        log.info("Configuring ServiceModule...");

        bind(ConfigService.class).to(ConfigServiceImpl.class).in(Scopes.SINGLETON);
        bind(ProfileService.class).to(ProfileServiceImpl.class).in(Scopes.SINGLETON);
        bind(GameService.class).to(GameServiceImpl.class).in(Scopes.SINGLETON);

        log.info("Configured ServiceModule successfully");
    }
}