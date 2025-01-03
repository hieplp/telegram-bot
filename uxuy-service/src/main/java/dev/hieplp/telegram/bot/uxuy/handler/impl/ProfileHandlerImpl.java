package dev.hieplp.telegram.bot.uxuy.handler.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.model.BaseProfile;
import dev.hieplp.telegram.bot.uxuy.handler.ProfileHandler;
import dev.hieplp.telegram.bot.uxuy.service.GameService;
import dev.hieplp.telegram.bot.uxuy.service.ProfileService;
import io.vertx.core.Future;
import io.vertx.core.eventbus.Message;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor(onConstructor = @__({@Inject}))
public class ProfileHandlerImpl implements ProfileHandler {

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Private fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final ProfileService service;
    private final GameService gameService;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Methods
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void register(Message<String> msg) {
        log.info("Handle profile register: {}", msg.body());
        Future.await(service.register(msg.body()));
        msg.reply(StatusCode.SUCCESS);
    }

    @Override
    public void update(Message<BaseProfile> msg) {
        log.info("Handle profile update: {}", msg.body());
        var profile = msg.body();
        this.service.update(profile)
                .onSuccess(v -> {
                    log.trace("Profile updated successfully: {}", profile.getId());
                    this.gameService.claimFarming(profile.getId());
                    this.gameService.claimTasks(profile.getId());
                });
        msg.reply(StatusCode.SUCCESS);
    }
}
