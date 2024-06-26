package dev.hieplp.telegram.bot.common.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class BlumProfile extends CommonProfile {
    private Boolean taskSolved;

    private Boolean gamePlayed;
}
