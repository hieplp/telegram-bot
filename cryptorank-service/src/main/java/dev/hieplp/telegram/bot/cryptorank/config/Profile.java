package dev.hieplp.telegram.bot.cryptorank.config;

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

    private Boolean activeFarming = false;

    private Long nextClaimedAt = 0L;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public Profile(BaseProfile profile) {
        super(profile);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @JsonIgnore
    public Boolean canClaim() {
        return System.currentTimeMillis() > nextClaimedAt;
    }

    @JsonIgnore
    public Boolean canNotClaim() {
        return !canClaim();
    }
}
