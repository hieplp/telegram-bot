package dev.hieplp.telegram.bot.nodewars.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EventEnum {
    REGISTER("register"),
    CHECKIN("checkin"),
    CLAIM("claim"),
    CLAIM_TASKS("claimTasks"),
    CLAIM_GAMES("claimGames"),
    ;

    private final String name;
}
