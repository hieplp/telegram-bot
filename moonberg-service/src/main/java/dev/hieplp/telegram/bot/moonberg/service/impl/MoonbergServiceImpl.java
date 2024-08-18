package dev.hieplp.telegram.bot.moonberg.service.impl;

import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.moonberg.config.Profile;
import dev.hieplp.telegram.bot.moonberg.service.MoonbergService;
import dev.hieplp.telegram.bot.moonberg.util.MoonbergUtil;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;

import static dev.hieplp.telegram.bot.moonberg.verticle.MoonbergVerticle.PROFILES;

@Slf4j
@RequiredArgsConstructor
public class MoonbergServiceImpl implements MoonbergService {

    private static final String HOST = "https://01373265.moonberg.ai/api";

    private static final String R_ID = "id";
    private static final String R_POINTS = "points";

    private final Vertx vertx;

    @Override
    public void register(List<Profile> profiles) {
        log.info("Register profiles: {}", profiles);
        profiles.forEach(this::save);
        log.debug("Registered profiles: {}", PROFILES);
    }

    @Override
    public Future<Profile> getUserInfo(Profile profile) {
        log.info("Get user info");
        return Future.future(promise -> {
            var headers = MoonbergUtil.getHeaders(profile);
            WebUtil.get(vertx, HOST + "/me/info?ref=1hFjgXValD", profile, headers)
                    .onSuccess(buffer -> {
                        log.info("Get user info successfully with response: {}", buffer);
                        var data = MoonbergUtil.toData(buffer);

                        var id = data.getString(R_ID);
                        profile.setMoonbergId(id);

                        var points = data.getLong(R_POINTS, 0L);
                        profile.setPoints(points);

                        this.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(promise::fail);
        });
    }

    @Override
    public void checkin(String profileId) {
        log.info("Checkin profile: {}", profileId);

        var profile = PROFILES.get(profileId);

        if (profile.cannotCheckin()) {
            log.warn("Cannot checkin profile: {}", profile);
            return;
        }

        this.getUserInfo(profile)
                .onSuccess(resProfile -> {
                    log.info("Checkin profile successfully: {}", profile);
                    resProfile.setNextCheckinAt(System.currentTimeMillis() + Duration.ofDays(1).toMillis());
                    this.save(resProfile);
                })
                .onFailure(err -> log.error("Cannot get user info", err));
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private void save(Profile profile) {
        PROFILES.put(profile.getId(), profile);
        log.debug("Saved profile: {}", profile);
    }

}
