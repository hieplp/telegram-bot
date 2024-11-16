package dev.hieplp.telegram.bot.cryptorank.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EventEnum {
    REGISTER("register"),
    CLAIM("claim"),
    CLAIM_TASKS("claimTasks"),
    ;

    private final String name;
}
