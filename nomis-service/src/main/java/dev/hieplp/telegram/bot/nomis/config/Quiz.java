package dev.hieplp.telegram.bot.nomis.config;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder
public class Quiz implements Serializable {
    private Integer id;
    private Boolean answer;
}
