package dev.hieplp.telegram.bot.yescoin.common.model;

import dev.hieplp.telegram.bot.common.model.BaseProfile;
import dev.hieplp.telegram.bot.common.util.TelegramUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class Profile extends BaseProfile {

    private Long tgId;
    private String tgFirstName;
    private String tgLastName;

    private long nextClaimedAt = 0L;
    private long nextCheckinAt = 0L;
    private int playPasses = 0;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public Profile(BaseProfile baseProfile) {
        super(baseProfile);

        //
        var tgUser = TelegramUtil.getTelegramUser(baseProfile.getQueryId());
        this.tgId = tgUser.getId();
        this.tgFirstName = tgUser.getFirstName();
        this.tgLastName = tgUser.getLastName();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public boolean canClaim() {
        return System.currentTimeMillis() > nextClaimedAt;
    }

    public boolean canNotClaim() {
        return !canClaim();
    }

    public boolean farmingStarted() {
        return nextClaimedAt > 0;
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public boolean canCheckin() {
        return System.currentTimeMillis() > nextCheckinAt;
    }

    public boolean canNotCheckin() {
        return !canCheckin();
    }


}
