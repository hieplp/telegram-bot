package dev.hieplp.telegram.bot.toma.config;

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

    private Long nextCheckinAt = 0L;

    private Long nextClaimedAt = 0L;

    private Integer playPasses = 0;

    public Profile(BaseProfile profile) {
        super(profile);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public Boolean canCheckin() {
        return System.currentTimeMillis() >= nextCheckinAt;
    }

    public Boolean cannotCheckin() {
        return !canCheckin();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public Boolean canClaim() {
        return System.currentTimeMillis() >= nextClaimedAt;
    }

    public Boolean cannotClaim() {
        return !canClaim();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    public Boolean canPlay() {
        return playPasses > 0;
    }

    public Boolean cannotPlay() {
        return !canPlay();
    }
}
