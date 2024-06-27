package dev.hieplp.telegram.bot.common.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ArixProfile extends CommonProfile {
    private Long claimedAt = 0L;
    private String id;
    private String firstName;
}
