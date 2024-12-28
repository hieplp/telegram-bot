package dev.hieplp.telegram.bot.midas.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EventEnum {
    REGISTER("register"),
    CHECKIN("checkin"),
    PLAY_GAMES("playGames"),
    CLAIM_TASKS("claimTasks"),
    ;

    private final String name;
}
