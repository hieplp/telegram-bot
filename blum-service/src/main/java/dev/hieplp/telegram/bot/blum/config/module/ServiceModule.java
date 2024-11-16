package dev.hieplp.telegram.bot.blum.config.module;

import com.google.inject.AbstractModule;
import com.google.inject.Scopes;
import dev.hieplp.telegram.bot.blum.service.GameService;
import dev.hieplp.telegram.bot.blum.service.ProfileService;
import dev.hieplp.telegram.bot.blum.service.impl.GameServiceImpl;
import dev.hieplp.telegram.bot.blum.service.impl.ProfileServiceImpl;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.common.service.impl.ConfigServiceImpl;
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