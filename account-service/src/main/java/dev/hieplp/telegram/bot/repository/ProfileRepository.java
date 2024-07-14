package dev.hieplp.telegram.bot.repository;

import dev.hieplp.telegram.bot.entity.ProfileEntity;
import dev.hieplp.telegram.bot.entity.ProviderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProfileRepository extends JpaRepository<ProfileEntity, String>, JpaSpecificationExecutor<ProviderEntity> {
    boolean existsByPhoneNumber(String phoneNumber);
}
