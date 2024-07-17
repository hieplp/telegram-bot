package dev.hieplp.telegram.bot.controller;

import dev.hieplp.telegram.bot.payload.CommonPaginationResponse;
import dev.hieplp.telegram.bot.payload.CommonResponse;
import dev.hieplp.telegram.bot.payload.group.CommonGroupRes;
import dev.hieplp.telegram.bot.payload.group.CreateGroupReq;
import dev.hieplp.telegram.bot.payload.group.GetGroupsReq;
import dev.hieplp.telegram.bot.payload.group.UpdateGroupReq;
import dev.hieplp.telegram.bot.service.GroupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/groups")
@CrossOrigin(origins = "*", maxAge = 3600)
public class GroupController {

    private final GroupService groupService;

    @PostMapping
    public CommonResponse<CommonGroupRes> create(@RequestBody CreateGroupReq req) {
        log.debug("Create group with request: {}", req);
        final var res = groupService.create(req);
        return CommonResponse.success(res);
    }

    @PutMapping("/{groupId}")
    public CommonResponse<CommonGroupRes> update(@PathVariable String groupId,
                                                 @RequestBody UpdateGroupReq req) {
        log.debug("Update group with groupId: {} and request: {}", groupId, req);
        final var res = groupService.update(groupId, req);
        return CommonResponse.success(res);
    }

    @GetMapping("/{groupId}")
    public CommonResponse<CommonGroupRes> get(@PathVariable String groupId) {
        log.debug("Get group with groupId: {}", groupId);
        final var res = groupService.findById(groupId);
        return CommonResponse.success(res);
    }

    @GetMapping
    public CommonResponse<CommonPaginationResponse<CommonGroupRes>> get(GetGroupsReq params) {
        log.debug("Get groups with request: {}", params);
        final var res = groupService.getList(params);
        return CommonResponse.success(res);
    }

    @GetMapping("/all")
    public CommonResponse<CommonPaginationResponse<CommonGroupRes>> getAll() {
        log.info("Get all groups");
        final var res = groupService.getList(new GetGroupsReq());
        return CommonResponse.success(res);
    }

}
