package dev.hieplp.telegram.bot.gamee.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ActivityModel {
    private String id;
    private String type;
    private Boolean claimed;
}
