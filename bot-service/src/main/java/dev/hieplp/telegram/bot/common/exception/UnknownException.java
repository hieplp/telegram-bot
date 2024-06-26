package dev.hieplp.telegram.bot.common.exception;

public class UnknownException extends BaseException {
    public UnknownException(String message) {
        super(message);
    }

    public UnknownException(String message, Throwable cause) {
        super(message, cause);
    }
}
