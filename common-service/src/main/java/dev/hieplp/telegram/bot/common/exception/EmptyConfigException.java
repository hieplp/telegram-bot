package dev.hieplp.telegram.bot.common.exception;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EmptyConfigException extends BaseException {
    public EmptyConfigException() {
        super("Empty config");
    }
}
