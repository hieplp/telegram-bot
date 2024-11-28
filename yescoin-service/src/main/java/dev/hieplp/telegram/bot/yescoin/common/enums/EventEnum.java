package dev.hieplp.telegram.bot.yescoin.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EventEnum {
    REGISTER("register"),
    CLAIM_OFFLINE("claimOffline"),
    CLAIM_COINS("claimCoins"),
    ;

    private final String name;
}
