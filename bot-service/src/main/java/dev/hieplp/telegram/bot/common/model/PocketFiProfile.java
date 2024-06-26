package dev.hieplp.telegram.bot.common.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class PocketFiProfile extends CommonProfile {
    private String phone;
    private Long claimedAt = 0L;
}
