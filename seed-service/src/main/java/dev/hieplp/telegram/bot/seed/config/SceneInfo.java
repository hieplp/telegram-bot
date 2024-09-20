package dev.hieplp.telegram.bot.seed.config;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SceneInfo {
    private String id;
    private List<Egg> eggs;
}
