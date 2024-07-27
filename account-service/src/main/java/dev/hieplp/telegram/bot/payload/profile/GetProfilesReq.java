package dev.hieplp.telegram.bot.payload.profile;

import dev.hieplp.telegram.bot.payload.CommonPaginationRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class GetProfilesReq extends CommonPaginationRequest {
    private String phoneNumber;
    private String proxyId;
    private String shopId;
    private String profileId;
    private String groupId;
    private String location;
}
