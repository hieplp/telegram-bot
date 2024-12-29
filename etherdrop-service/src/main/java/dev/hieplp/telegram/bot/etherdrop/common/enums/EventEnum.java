package dev.hieplp.telegram.bot.etherdrop.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EventEnum {
    REGISTER("register"),
    CLAIM_DAILY_BONUS("claimDailyBonus"),
    CLAIM_WELCOME_BONUS("claimWelcomeBonus"),
    CLAIM_TASKS("claimTasks"),
    PLACE_ORDERS("placeOrders"),
    ;

    private final String name;
}
