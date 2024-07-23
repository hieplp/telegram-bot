package dev.hieplp.telegram.bot.payload.gameprofile;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MiniGameProfileRes {
    private String profileId;
    private String queryId;
}
