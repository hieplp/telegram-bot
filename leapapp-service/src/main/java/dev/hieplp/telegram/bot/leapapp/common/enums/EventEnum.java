package dev.hieplp.telegram.bot.leapapp.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EventEnum {
    REGISTER("register"),
    CHECK_IN("checkIn"),
    HOUR_REWARD("hourReward"),
    PLAY_GAMES("playGames"),
    TASKS("tasks"),
    ;

    private final String name;
}
