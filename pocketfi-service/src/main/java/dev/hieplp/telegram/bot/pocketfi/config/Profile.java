package dev.hieplp.telegram.bot.pocketfi.config;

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

    private Long nextClaimedAt = 0L;

    private Long nextDailyClaimedAt = 0L;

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

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @JsonIgnore
    public Boolean canClaimDaily() {
        return System.currentTimeMillis() > nextDailyClaimedAt;
    }

    @JsonIgnore
    public Boolean canNotClaimDaily() {
        return !canClaimDaily();
    }

}
