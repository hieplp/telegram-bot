package dev.hieplp.telegram.bot.common.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

@EqualsAndHashCode(callSuper = true)
@Data
@ToString(callSuper = true)
@Accessors(chain = true)
public class MatchQuestProfile extends CommonProfile {
    private Long uid;
    private String firstName;
    private String lastName;
    private String username;
    private Long nextClaimedAt = 0L;
}
