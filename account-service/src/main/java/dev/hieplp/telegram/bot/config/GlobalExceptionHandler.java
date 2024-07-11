package dev.hieplp.telegram.bot.config;


import dev.hieplp.telegram.bot.common.exception.BadRequestException;
import dev.hieplp.telegram.bot.common.exception.DuplicateException;
import dev.hieplp.telegram.bot.common.exception.NotFoundException;
import dev.hieplp.telegram.bot.common.exception.UnauthorizedException;
import dev.hieplp.telegram.bot.payload.CommonResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.nio.file.AccessDeniedException;

@Slf4j
@ControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<CommonResponse<?>> handleBadRequestException(BadRequestException e) {
        log.error("Bad request exception: {}", e.getMessage());
        return ResponseEntity.ok(CommonResponse.badRequest());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<CommonResponse<?>> handleAccessDeniedException(AccessDeniedException e) {
        log.error("Access denied exception: {}", e.getMessage());
        return ResponseEntity.ok(CommonResponse.forbidden());
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<CommonResponse<?>> handleNotFoundException(NotFoundException e) {
        log.error("Not found exception: {}", e.getMessage());
        return ResponseEntity.ok(CommonResponse.notFound());
    }

    @ExceptionHandler(DuplicateException.class)
    public ResponseEntity<CommonResponse<?>> handleDuplicatedException(DuplicateException e) {
        log.error("Duplicated exception: {}", e.getMessage());
        return ResponseEntity.ok(CommonResponse.duplicated());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<CommonResponse<?>> handleUnauthorizedException(UnauthorizedException e) {
        log.error("Unauthorized exception: {}", e.getMessage());
        return ResponseEntity.ok(CommonResponse.unauthorized());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<CommonResponse<?>> handleException(Exception e) {
        if (e instanceof HttpMessageNotReadableException) {
            log.warn("Ignore HttpMessageNotReadableException");
            return null;
        }

        log.error("Internal server error: ", e);
        return ResponseEntity.ok(CommonResponse.internalServerError());
    }
}
