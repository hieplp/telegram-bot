package dev.hieplp.telegram.bot.frogfarm.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EventEnum {
    REGISTER("register"),
    REWARD("reward"),
    CHECK_IN("checkIn"),
    TASKS("tasks"),
    ;

    private final String name;
}
