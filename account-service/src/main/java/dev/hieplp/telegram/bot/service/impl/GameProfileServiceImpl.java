package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.entity.GameProfileEntity;
import dev.hieplp.telegram.bot.payload.gameprofile.CommonGameProfileRes;
import dev.hieplp.telegram.bot.payload.gameprofile.SaveGameProfileReq;
import dev.hieplp.telegram.bot.service.GameProfileService;
import dev.hieplp.telegram.bot.store.GameProfileStore;
import dev.hieplp.telegram.bot.store.GameStore;
import dev.hieplp.telegram.bot.store.ProfileStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GameProfileServiceImpl implements GameProfileService {

    private final GameStore gameStore;
    private final ProfileStore profileStore;
    private final GameProfileStore gameProfileStore;

    @Override
    public CommonGameProfileRes save(SaveGameProfileReq req) {
        log.info("Save game profile request: {}", req);

        final var profile = profileStore.findById(req.profileId());
        final var game = gameStore.findById(req.gameId());

        var entity = new GameProfileEntity();
        entity.setGame(game);
        entity.setProfile(profile);
        entity.setQueryId(req.queryId());

        entity = gameProfileStore.save(entity);
        log.info("Save game profile entity: {}", entity);

        return new CommonGameProfileRes(entity);
    }

    @Override
    public List<CommonGameProfileRes> saveAll(List<SaveGameProfileReq> reqs) {
        log.info("Save all game profile request: {}", reqs);

        final var gameIds = new ArrayList<String>();
        final var profileIds = new ArrayList<String>();
        reqs.forEach(req -> {
            gameIds.add(req.gameId());
            profileIds.add(req.profileId());
        });
        final var gameMap = gameStore.getGameMap(gameIds);
        final var profileMap = profileStore.getProfileMap(profileIds);

        final var entities = new ArrayList<GameProfileEntity>();
        reqs.forEach(req -> {
            final var game = gameMap.get(req.gameId());
            final var profile = profileMap.get(req.profileId());
            final var entity = new GameProfileEntity();
            entity.setGame(game);
            entity.setProfile(profile);
            entity.setQueryId(req.queryId());
            entities.add(entity);
        });

        final var savedEntities = gameProfileStore.saveAll(entities);
        log.debug("Saved game profile entities: {}", savedEntities);

        return CommonGameProfileRes.from(savedEntities);
    }
}
