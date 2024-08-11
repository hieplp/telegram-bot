package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.client.TelegramClient;
import dev.hieplp.telegram.bot.common.exception.UnknownException;
import dev.hieplp.telegram.bot.common.utils.JsonUtils;
import dev.hieplp.telegram.bot.entity.GameProfileEntity;
import dev.hieplp.telegram.bot.entity.ProfileEntity;
import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.gameprofile.*;
import dev.hieplp.telegram.bot.payload.telegram.GetTelegramDataReq;
import dev.hieplp.telegram.bot.service.GameProfileService;
import dev.hieplp.telegram.bot.store.GameProfileStore;
import dev.hieplp.telegram.bot.store.GameStore;
import dev.hieplp.telegram.bot.store.ProfileStore;
import dev.hieplp.telegram.bot.store.ProxyStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GameProfileServiceImpl implements GameProfileService {

    private final GameStore gameStore;
    private final ProxyStore proxyStore;
    private final ProfileStore profileStore;
    private final GameProfileStore gameProfileStore;

    private final TelegramClient telegramClient;

    @Override
    public CommonGameProfileRes save(String gameId, SaveGameProfileReq req) {
        log.info("Save profile for game: {} with request: {}", gameId, req);

        final var profile = profileStore.findById(req.profileId());
        final var game = gameStore.findById(gameId);

        var entity = new GameProfileEntity();
        entity.setGame(game);
        entity.setProfile(profile);
        entity.setQueryId(req.queryId());

        entity = gameProfileStore.save(entity);
        log.info("Save game profile entity: {}", entity);

        return new CommonGameProfileRes(entity);
    }

    @Override
    public List<CommonGameProfileRes> saveAll(String gameId, List<SaveGameProfileReq> reqs) {
        log.info("Save all profiles for game: {} with request: {}", gameId, reqs);

        //
        final var profileIds = reqs.stream()
                .map(SaveGameProfileReq::profileId)
                .toList();
        final var profileMap = profileStore.getProfileMap(profileIds);

        //
        final var gameEntity = gameStore.findById(gameId);

        //
        final var entities = new ArrayList<GameProfileEntity>();
        reqs.forEach(req -> {
            final var profile = profileMap.get(req.profileId());
            final var entity = GameProfileEntity.builder()
                    .queryId(req.queryId())
                    .game(gameEntity)
                    .profile(profile)
                    .build();
            entities.add(entity);
        });

        final var savedEntities = gameProfileStore.saveAll(entities);
        log.debug("Saved game profile entities: {}", savedEntities);

        return CommonGameProfileRes.from(savedEntities);
    }

    @Override
    public CommonPaginationResponse<CommonGameProfileRes> findAll(String gameId, GetGameProfilesReq req) {
        log.info("Find all profiles for game: {} with request: {}", gameId, req);

        //
        final var gameEntity = gameStore.findById(gameId);

        //
        final var profilePage = profileStore.findAll(req);
        final var profileMap = profilePage.getContent().stream()
                .map(profileEntity -> new CommonGameProfileRes(gameEntity, profileEntity))
                .collect(Collectors.toMap(
                        CommonGameProfileRes::getProfileId,
                        Function.identity()
                ));

        //
        final var gameProfileEntities = gameProfileStore.findAll(gameId, profileMap.keySet());
        gameProfileEntities.forEach(entity -> {
            final var profileId = entity.getProfile().getProfileId();
            if (!profileMap.containsKey(profileId)) {
                return;
            }
            final var profile = profileMap.get(profileId);
            profile.setQueryId(entity.getQueryId());
            profile.setLastModifiedAt(entity.getLastModifiedAt());
        });

        return new CommonPaginationResponse<>(profilePage, new ArrayList<>(profileMap.values()));
    }

    @Override
    public Map<String, Object> getAllProfilesConfig(String gameId) {
        log.info("Get all profiles config for game: {}", gameId);

        var obj = new HashMap<String, Object>();

        final var game = gameStore.findById(gameId);
        obj.put("durationInMinutes", game.getDurationInSecs() / 60);
        obj.putAll(JsonUtils.toMap(game.getAdditionalInfo()));

        final var profileEntities = gameProfileStore.findAllByGame(game);
        var profiles = profileEntities.stream()
                .filter(entity -> !ObjectUtils.isEmpty(entity.getQueryId()))
                .map(MiniGameProfileRes::new)
                .toList();
        obj.put("profiles", profiles);


        final var proxyEntities = proxyStore.findAll();
        var proxies = proxyEntities.stream()
                .map(MiniProxyRes::new)
                .toList();
        obj.put("proxies", proxies);

        obj.put("runInstantly", true);

        return obj;
    }

    @Override
    public GameProfileStatisticRes getStatistics(String gameId) {
        log.info("Get statistic for game: {}", gameId);

        final var profiles = profileStore.findAll();
        final var profileIds = profiles.stream()
                .map(ProfileEntity::getProfileId)
                .collect(Collectors.toSet());

        final var gameProfileEntities = gameProfileStore.findAll(gameId, profileIds);
        final var active = gameProfileEntities.stream()
                .filter(entity -> !ObjectUtils.isEmpty(entity.getQueryId()))
                .count();
        final var inactive = profiles.size() - active;

        return GameProfileStatisticRes.builder()
                .total(profiles.size())
                .active(active)
                .inactive(inactive)
                .build();
    }

    @Override
    public CommonGameProfileRes saveTData(String gameId, String profileId) {
        log.info("Save telegram data for game: {} and profile: {}", gameId, profileId);

        final var game = gameStore.findById(gameId);
        final var profile = profileStore.findById(profileId);

        final var request = GetTelegramDataReq.builder()
                .botPeer(game.getBotPeer())
                .botUrl(game.getBotUrl())
                .botRef(game.getBotRef())
                .phone(profile.getPhoneNumber())
                .queryIdType(game.getQueryIdType())
                .build();

        if (Objects.nonNull(profile.getProxy())) {
            var proxy = profile.getProxy();
            request.setProxyHost(proxy.getHost());
            request.setProxyPort(proxy.getPort());
            request.setProxyUser(proxy.getUsername());
            request.setProxyPassword(proxy.getPassword());
        }

        final var telegramData = telegramClient.getTelegramData(request);

        if (telegramData == null) {
            throw new UnknownException("Telegram data is null");
        }

        if (telegramData.getStatus() != 200) {
            throw new UnknownException("Telegram data status is not 200");
        }

        if (telegramData.getQueryId() == null) {
            throw new UnknownException("Telegram data queryId is null");
        }

        final var gameProfileEntity = GameProfileEntity.builder()
                .game(game)
                .profile(profile)
                .queryId(telegramData.getQueryId())
                .build();
        final var savedEntity = gameProfileStore.save(gameProfileEntity);
        log.debug("Saved game profile entity: {}", savedEntity);

        return new CommonGameProfileRes(savedEntity);
    }
}
