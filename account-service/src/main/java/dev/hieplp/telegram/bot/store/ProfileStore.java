package dev.hieplp.telegram.bot.store;

import dev.hieplp.telegram.bot.entity.ProfileEntity;

public interface ProfileStore {
    ProfileEntity save(ProfileEntity entity);

    ProfileEntity findById(String profileId);

    boolean existsByPhoneNumber(String phoneNumber);
}
