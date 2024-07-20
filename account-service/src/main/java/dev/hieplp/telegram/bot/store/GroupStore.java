package dev.hieplp.telegram.bot.store;

import dev.hieplp.telegram.bot.entity.GroupEntity;
import dev.hieplp.telegram.bot.payload.group.GetGroupsReq;
import org.springframework.data.domain.Page;

import java.util.List;

public interface GroupStore {
    GroupEntity save(GroupEntity entity);

    GroupEntity findById(String id);

    Page<GroupEntity> get(GetGroupsReq req);

    List<GroupEntity> findAll();

    List<GroupEntity> findAllById(List<String> id);
}
