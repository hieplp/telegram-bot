package dev.hieplp.telegram.bot.toma.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EventEnum {
    REGISTER("register"),
    CLAIM("claim"),
    CLAIM_CHECKIN("claimCheckin"),
    CLAIM_GAMES("claimGames"),
    ;

    private final String name;
}
