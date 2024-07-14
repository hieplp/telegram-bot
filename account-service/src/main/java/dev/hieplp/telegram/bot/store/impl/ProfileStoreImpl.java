package dev.hieplp.telegram.bot.store.impl;

import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.entity.ProfileEntity;
import dev.hieplp.telegram.bot.repository.ProfileRepository;
import dev.hieplp.telegram.bot.store.ProfileStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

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
}
