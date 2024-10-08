package dev.hieplp.telegram.bot.tonstation.config;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.hieplp.telegram.bot.common.model.BaseProfile;
import dev.hieplp.telegram.bot.common.util.TelegramUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
@ToString(callSuper = true)
public class Profile extends BaseProfile {

    private Long tgId;

    private String tonStationId;

    //
    private Long nextMineAt = 0L;

    //
    private Integer collectSeqNo = 0;

    private Long balance = 0L;

    private Long totalEarn = 0L;

    private Long coinPoolLeft = 0L;

    // Trade
    private Boolean tradeStarted = false;
    private Boolean tradeCompleted = false;
    private Long lastTradedAt = 0L;
    private Long nextTradeAt = 0L;

    // Check in
    private Long lastCheckedInAt = 0L;
    private Long nextCheckInAt = 0L;


    private Boolean activeFarming = false;

    private Long nextClaimedAt = 0L;

    private String claimStatus = "none";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public Profile(BaseProfile profile) {
        super(profile);

        var tgUser = TelegramUtil.getTelegramUser(getQueryId());
        this.tgId = tgUser.getId();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @JsonIgnore
    public Boolean canMine() {
        return System.currentTimeMillis() > nextMineAt;
    }

    @JsonIgnore
    public Boolean canNotMine() {
        return !canMine();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @JsonIgnore
    public Boolean canTrade() {
        return System.currentTimeMillis() > nextTradeAt;
    }

    @JsonIgnore
    public Boolean canNotTrade() {
        return !canTrade();
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    @JsonIgnore
    public Boolean canCheckIn() {
        return System.currentTimeMillis() > nextCheckInAt;
    }

    @JsonIgnore
    public Boolean canNotCheckIn() {
        return !canCheckIn();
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
