package dev.hieplp.telegram.bot.store;

import dev.hieplp.telegram.bot.entity.ProfileEntity;
import dev.hieplp.telegram.bot.payload.profile.GetProfilesReq;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

public interface ProfileStore {
    ProfileEntity save(ProfileEntity entity);

    ProfileEntity findById(String profileId);

    boolean existsByPhoneNumber(String phoneNumber);

    Page<ProfileEntity> findAll(GetProfilesReq req);

    List<ProfileEntity> findAll();

    List<ProfileEntity> saveAll(List<ProfileEntity> entities);

    Map<String, ProfileEntity> getProfileMap(List<String> profileIds);
}
