package dev.hieplp.telegram.bot.mq.config;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.hieplp.telegram.bot.common.model.BaseProfile;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@ToString(callSuper = true)
public class Profile extends BaseProfile {
    private Long uid;
    private String firstName;
    private String lastName;
    private String username;

    private Long nextClaimedAt = 0L;

    @JsonIgnore
    public boolean canClaim() {
        return System.currentTimeMillis() > nextClaimedAt;
    }

    @JsonIgnore
    public boolean canNotClaim() {
        return !canClaim();
    }
}
