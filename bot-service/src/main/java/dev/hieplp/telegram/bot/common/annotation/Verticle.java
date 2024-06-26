package dev.hieplp.telegram.bot.common.annotation;

import dev.hieplp.telegram.bot.common.enums.VerticleType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({
        ElementType.METHOD,
        ElementType.TYPE
})
@Retention(RetentionPolicy.RUNTIME)
public @interface Verticle {
    VerticleType type() default VerticleType.STANDARD;

    String configuration() default "";
}
