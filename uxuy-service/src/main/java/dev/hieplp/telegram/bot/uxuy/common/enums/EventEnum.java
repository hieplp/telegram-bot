package dev.hieplp.telegram.bot.uxuy.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EventEnum {
    REGISTER("register"),
    CLAIM_FARMING("claimFarming"),
    CLAIM_TASKS("claimTasks"),
    UPDATE_PROFILE("updateProfile"),
    ;

    private final String name;
}
