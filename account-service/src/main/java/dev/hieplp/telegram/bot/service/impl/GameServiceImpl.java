package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.enums.game.GameStatus;
import dev.hieplp.telegram.bot.common.utils.JsonUtils;
import dev.hieplp.telegram.bot.entity.GameEntity;
import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.game.CommonGameRes;
import dev.hieplp.telegram.bot.payload.game.CreateGameReq;
import dev.hieplp.telegram.bot.payload.game.GetGamesReq;
import dev.hieplp.telegram.bot.payload.game.UpdateGameReq;
import dev.hieplp.telegram.bot.service.GameService;
import dev.hieplp.telegram.bot.store.GameStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GameServiceImpl implements GameService {

    private final GameStore gameStore;
    private final Environment environment;

    @Override
    public CommonGameRes create(CreateGameReq req) {
        log.info("Create game with request: {}", req);

        var entity = new GameEntity();
        BeanUtils.copyProperties(req, entity);
        entity.setStatus(GameStatus.ACTIVE);
        entity.setAdditionalInfo(JsonUtils.toJson(req.additionalInfo()));

        entity = gameStore.save(entity);
        log.debug("Game created: {}", entity);

        return new CommonGameRes(entity);
    }

    @Override
    public CommonGameRes update(String gameId, UpdateGameReq req) {
        log.info("Update game with gameId: {} and request: {}", gameId, req);

        var entity = gameStore.findById(gameId);

        var isUpdated = false;

        if (!ObjectUtils.nullSafeEquals(req.name(), entity.getName())) {
            entity.setName(req.name());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.description(), entity.getDescription())) {
            entity.setDescription(req.description());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.refLink(), entity.getRefLink())) {
            entity.setRefLink(req.refLink());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.type(), entity.getType())) {
            entity.setType(req.type());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.status(), entity.getStatus())) {
            entity.setStatus(req.status());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.durationInSecs(), entity.getDurationInSecs())) {
            entity.setDurationInSecs(req.durationInSecs());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.additionalInfo(), entity.getAdditionalInfo())) {
            entity.setAdditionalInfo(JsonUtils.toJson(req.additionalInfo()));
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.botPeer(), entity.getBotPeer())) {
            entity.setBotPeer(req.botPeer());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.botUrl(), entity.getBotUrl())) {
            entity.setBotUrl(req.botUrl());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.botRef(), entity.getBotRef())) {
            entity.setBotRef(req.botRef());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.queryIdType(), entity.getQueryIdType())) {
            entity.setQueryIdType(req.queryIdType());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.fileConfigName(), entity.getFileConfigName())) {
            entity.setFileConfigName(req.fileConfigName());
            isUpdated = true;
        }

        if (isUpdated) {
            entity = gameStore.save(entity);
            log.debug("Game updated: {}", entity);
        }

        return new CommonGameRes(entity);
    }

    @Override
    public CommonGameRes findById(String gameId) {
        log.info("Find game by gameId: {}", gameId);
        final var entity = gameStore.findById(gameId);
        return new CommonGameRes(entity);
    }

    @Override
    public List<CommonGameRes> findAll() {
        log.info("Find all games");
        final var entities = gameStore.findAll();
        return CommonGameRes.from(entities);
    }

    @Override
    public CommonPaginationResponse<CommonGameRes> findAll(GetGamesReq req) {
        log.info("Find all games with request: {}", req);
        var page = gameStore.findAll(req);
        return new CommonPaginationResponse<>(page, CommonGameRes.from(page.getContent()));
    }
}
