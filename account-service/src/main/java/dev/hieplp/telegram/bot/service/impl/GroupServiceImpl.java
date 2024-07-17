package dev.hieplp.telegram.bot.service.impl;

import dev.hieplp.telegram.bot.common.enums.group.GroupStatus;
import dev.hieplp.telegram.bot.entity.GroupEntity;
import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.group.CommonGroupRes;
import dev.hieplp.telegram.bot.payload.group.CreateGroupReq;
import dev.hieplp.telegram.bot.payload.group.GetGroupsReq;
import dev.hieplp.telegram.bot.payload.group.UpdateGroupReq;
import dev.hieplp.telegram.bot.service.GroupService;
import dev.hieplp.telegram.bot.store.GroupStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GroupServiceImpl implements GroupService {

    private final GroupStore groupStore;

    @Override
    public CommonGroupRes create(CreateGroupReq req) {
        log.info("Create group with request: {}", req);

        var entity = new GroupEntity();
        BeanUtils.copyProperties(req, entity);
        entity.setStatus(GroupStatus.ACTIVE);
        entity = groupStore.save(entity);

        return new CommonGroupRes(entity);
    }

    @Override
    public CommonGroupRes update(String groupId, UpdateGroupReq req) {
        log.info("Update group with groupId: {} and request: {}", groupId, req);

        var entity = groupStore.findById(groupId);

        var isUpdated = false;

        if (!ObjectUtils.nullSafeEquals(req.name(), entity.getName())) {
            entity.setName(req.name());
            isUpdated = true;
        }

        if (!ObjectUtils.nullSafeEquals(req.description(), entity.getDescription())) {
            entity.setDescription(req.description());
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

        if (isUpdated) {
            entity = groupStore.save(entity);
            log.debug("Group entity updated: {}", entity);
        }

        return new CommonGroupRes(entity);
    }

    @Override
    public CommonGroupRes findById(String groupId) {
        log.info("Find group by groupId: {}", groupId);
        final var entity = groupStore.findById(groupId);
        return new CommonGroupRes(entity);
    }

    @Override
    public CommonPaginationResponse<CommonGroupRes> getList(GetGroupsReq req) {
        log.info("Get list of group entities with request: {}", req);
        final var page = groupStore.get(req);
        return new CommonPaginationResponse<>(page, CommonGroupRes.from(page.getContent()));
    }

    @Override
    public List<CommonGroupRes> findAll() {
        log.info("Get all group entities");
        final var entities = groupStore.findAll();
        return CommonGroupRes.from(entities);
    }
}
