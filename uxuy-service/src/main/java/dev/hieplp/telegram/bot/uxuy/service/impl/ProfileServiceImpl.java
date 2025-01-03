package dev.hieplp.telegram.bot.uxuy.service.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.model.BaseProfile;
import dev.hieplp.telegram.bot.common.service.ConfigService;
import dev.hieplp.telegram.bot.uxuy.common.model.Config;
import dev.hieplp.telegram.bot.uxuy.common.model.Profile;
import dev.hieplp.telegram.bot.uxuy.service.ProfileService;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class ProfileServiceImpl implements ProfileService {

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Private fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final Config config;

    private final ConcurrentMap<String, Profile> profiles;

    private final ConfigService configService;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Register
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public Future<Void> register(String gameId) {
        log.info("Register profile: {}", gameId);
        return Future.future(promise -> {
            var baseConfig = Future.await(configService.getConfig(vertx, config, gameId));
            baseConfig.getProfiles().forEach(this::saveProfile);
            log.debug("Registered profile: {} with total profiles: {}", gameId, profiles.size());
            promise.complete();
        });
    }

    @Override
    public Future<Void> update(BaseProfile profile) {
        log.info("Update profile: {}", profile.getId());
        this.saveProfile(profile);
        return Future.succeededFuture();
    }

    private void saveProfile(BaseProfile baseProfile) {
        var profile = get(baseProfile.getId());
        if (Objects.isNull(profile)) {
            log.debug("New profile is created: {}", baseProfile.getId());
            profile = new Profile(baseProfile);
            save(profile);
        } else {
            log.debug("Profile is existed: {}", baseProfile.getId());
            if (profile.isChanged(baseProfile)) {
                log.debug("Profile is changed: {}", baseProfile.getId());
                profile.update(baseProfile);
                save(profile);
            } else {
                log.debug("Profile is not changed: {}", baseProfile.getId());
            }
        }
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Get
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public Profile get(String id) {
        log.info("Get profile: {}", id);
        return profiles.get(id);
    }

    @Override
    public List<Profile> getAll() {
        log.info("Get all profiles");
        return List.copyOf(profiles.values());
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Save
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void save(Profile profile) {
        log.info("Save profile: {}", profile.getId());
        log.debug("Saved profile: {}", profile);
        profiles.put(profile.getId(), profile);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Delete
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void delete(String id) {
        log.info("Delete profile: {}", id);
        profiles.remove(id);
    }

    @Override
    public void delete(Profile profile) {
        delete(profile.getId());
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Count
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public int size() {
        return profiles.size();
    }
}
