package dev.hieplp.telegram.bot.store;

import dev.hieplp.telegram.bot.entity.ProfileEntity;
import dev.hieplp.telegram.bot.payload.profile.GetProfilesReq;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProfileStore {
    ProfileEntity save(ProfileEntity entity);

    ProfileEntity findById(String profileId);

    boolean existsByPhoneNumber(String phoneNumber);

    Page<ProfileEntity> findAll(GetProfilesReq req);

    List<ProfileEntity> findAll();

    List<ProfileEntity> saveAll(List<ProfileEntity> entities);
}
