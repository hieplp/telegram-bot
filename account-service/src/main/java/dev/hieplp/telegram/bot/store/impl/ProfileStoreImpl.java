package dev.hieplp.telegram.bot.store.impl;

import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.entity.ProfileEntity;
import dev.hieplp.telegram.bot.payload.profile.GetProfilesReq;
import dev.hieplp.telegram.bot.repository.ProfileRepository;
import dev.hieplp.telegram.bot.store.ProfileStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProfileStoreImpl implements ProfileStore {

    private final ProfileRepository repository;

    @Override
    public ProfileEntity save(ProfileEntity entity) {
        log.info("Save entity: {}", entity);
        return repository.save(entity);
    }

    @Override
    public ProfileEntity findById(String profileId) {
        log.info("Find by id: {}", profileId);
        return repository.findById(profileId).orElseThrow(() -> {
            log.error("Profile not found: {}", profileId);
            return new NotFoundException("Profile not found: " + profileId);
        });
    }

    @Override
    public boolean existsByPhoneNumber(String phoneNumber) {
        log.info("Check exists by phone number: {}", phoneNumber);
        return repository.existsByPhoneNumber(phoneNumber);
    }

    @Override
    public Page<ProfileEntity> findAll(GetProfilesReq req) {
        log.info("Find all with request: {}", req);
        return repository.findAll(req.toPageable());
    }

    @Override
    public List<ProfileEntity> findAll() {
        log.info("Find all");
        return repository.findAll();
    }

    @Override
    public List<ProfileEntity> saveAll(List<ProfileEntity> entities) {
        log.info("Save all entities: {}", entities);
        return repository.saveAll(entities);
    }

    @Override
    public Map<String, ProfileEntity> getProfileMap(List<String> profileIds) {
        log.info("Get profile map by ids: {}", profileIds);
        final var profiles = repository.findAllById(profileIds);
        return profiles.stream().collect(
                Collectors.toMap(
                        ProfileEntity::getProfileId,
                        Function.identity()
                )
        );
    }
}
