package dev.hieplp.telegram.bot.service;

import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.group.CommonGroupRes;
import dev.hieplp.telegram.bot.payload.group.CreateGroupReq;
import dev.hieplp.telegram.bot.payload.group.GetGroupsReq;
import dev.hieplp.telegram.bot.payload.group.UpdateGroupReq;

import java.util.List;

public interface GroupService {
    CommonGroupRes create(CreateGroupReq req);

    CommonGroupRes update(String groupId, UpdateGroupReq req);

    CommonGroupRes findById(String groupId);

    CommonPaginationResponse<CommonGroupRes> getList(GetGroupsReq req);

    List<CommonGroupRes> findAll();
}
