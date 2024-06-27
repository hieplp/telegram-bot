package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.model.GameeProfile;
import dev.hieplp.telegram.bot.service.GameeService;
import io.vertx.core.Vertx;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class GameeServiceImpl implements GameeService {

    private final Vertx vertx;

    public GameeServiceImpl(Vertx vertx) {
        this.vertx = vertx;
    }

    @Override
    public void register(List<GameeProfile> gameeProfiles) {

    }

    @Override
    public void claim(String phone) {

    }
}
