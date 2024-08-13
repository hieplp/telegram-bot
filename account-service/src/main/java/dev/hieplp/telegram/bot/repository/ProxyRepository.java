package dev.hieplp.telegram.bot.repository;

import dev.hieplp.telegram.bot.entity.ProxyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Set;

public interface ProxyRepository extends JpaRepository<ProxyEntity, String> {
    @Query(value = """
            SELECT *
              FROM proxy
             WHERE CONCAT(type, ':', host, ':', port) IN :proxies
            """, nativeQuery = true)
    List<ProxyEntity> findAllByHostAndPortAndType(List<String> proxies);

    List<ProxyEntity> findAllByHostIn(Set<String> host);
}
