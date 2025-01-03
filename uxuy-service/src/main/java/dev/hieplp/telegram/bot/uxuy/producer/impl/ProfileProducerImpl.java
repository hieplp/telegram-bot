package dev.hieplp.telegram.bot.uxuy.producer.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.model.BaseProfile;
import dev.hieplp.telegram.bot.common.util.TimeUtil;
import dev.hieplp.telegram.bot.uxuy.common.enums.EventEnum;
import dev.hieplp.telegram.bot.uxuy.common.model.Config;
import dev.hieplp.telegram.bot.uxuy.producer.ProfileProducer;
import io.vertx.core.Vertx;
import io.vertx.core.eventbus.EventBus;
import io.vertx.core.json.Json;
import io.vertx.ext.web.RoutingContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor(onConstructor = @__({@Inject}))
public class ProfileProducerImpl implements ProfileProducer {

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Private fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final Config config;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Methods
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void init(EventBus eb) {
        log.info("Initializing profile-producer...");
        reloadProfiles(eb);
        log.info("Initialized profile-producer");
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Reload profiles
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void reloadProfiles(EventBus eb) {
        if (config.getReloadInMinutes() <= 0) {
            log.info("Reload profile is disabled");
            return;
        }

        var schedulerId = vertx.setPeriodic(TimeUtil.toMillis(config.getReloadInMinutes()), id -> {
            log.info("Reload profiles");
            eb.publish(EventEnum.REGISTER.getName(), config.getGameId());
        });
        log.info("Scheduled reload profiles with id: {}", schedulerId);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Update profile
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void update(RoutingContext ctx) {
        log.info("Updating profile...");
        ctx.request().bodyHandler(body -> {
            try {
                var profile = Json.decodeValue(body, BaseProfile.class);
                vertx.eventBus().publish(EventEnum.UPDATE_PROFILE.getName(), profile);
                ctx.response().end("Profile updated");
            } catch (Exception e) {
                log.error("Failed to update profile", e);
                ctx.response().end("Failed to update profile");
            }
        });
    }
}
