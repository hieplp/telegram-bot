package dev.hieplp.telegram.bot.common.exception;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class NotFoundException extends BaseException {
    public NotFoundException(Object id) {
        super("Not found object with id: " + id);
        log.error("Not found object with id: {}", id);
    }
}
