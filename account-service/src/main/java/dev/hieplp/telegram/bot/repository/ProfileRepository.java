package dev.hieplp.telegram.bot.repository;

import dev.hieplp.telegram.bot.entity.ProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProfileRepository extends JpaRepository<ProfileEntity, String>, JpaSpecificationExecutor<ProfileEntity> {
    boolean existsByPhoneNumber(String phoneNumber);
}
