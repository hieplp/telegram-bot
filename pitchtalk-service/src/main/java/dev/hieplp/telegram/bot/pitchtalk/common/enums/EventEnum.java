package dev.hieplp.telegram.bot.pitchtalk.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EventEnum {
    REGISTER("register"),
    FARM("farm"),
    TASKS("tasks"),
    ;

    private final String name;
}
