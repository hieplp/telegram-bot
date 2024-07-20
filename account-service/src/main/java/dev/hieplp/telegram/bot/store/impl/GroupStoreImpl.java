package dev.hieplp.telegram.bot.store.impl;

import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.entity.GroupEntity;
import dev.hieplp.telegram.bot.payload.group.GetGroupsReq;
import dev.hieplp.telegram.bot.repository.GroupRepository;
import dev.hieplp.telegram.bot.store.GroupStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class GroupStoreImpl implements GroupStore {

    private final GroupRepository repository;

    @Override
    public GroupEntity save(GroupEntity entity) {
        log.info("Save group entity: {}", entity);
        return repository.save(entity);
    }

    @Override
    public GroupEntity findById(String id) {
        log.info("Find by id: {}", id);
        return repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Group entity not found by id: {}", id);
                    return new NotFoundException("Group entity not found by id: " + id);
                });
    }

    @Override
    public Page<GroupEntity> get(GetGroupsReq req) {
        log.info("Get list of group entities with request: {}", req);
        return repository.findAll(req.toPageable());
    }

    @Override
    public List<GroupEntity> findAll() {
        log.info("Get all group entities");
        return repository.findAll();
    }

    @Override
    public List<GroupEntity> findAllById(List<String> ids) {
        log.info("Get all group entities by ids: {}", ids);
        return repository.findAllById(ids);
    }
}
