package dev.hieplp.telegram.bot.cell.config;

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

    private Long storageFillsAt = 0L;

    private Long bonusClaimedAt = 0L;

    private Long energyAmount = 0L;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @JsonIgnore
    public boolean canClaimStorage() {
        return System.currentTimeMillis() > storageFillsAt;
    }

    @JsonIgnore
    public boolean canNotClaimStorage() {
        return !canClaimStorage();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @JsonIgnore
    public boolean canClaimTaps() {
        return bonusClaimedAt > 0;
    }

    @JsonIgnore
    public boolean canNotClaimTaps() {
        return !canClaimTaps();
    }
}
