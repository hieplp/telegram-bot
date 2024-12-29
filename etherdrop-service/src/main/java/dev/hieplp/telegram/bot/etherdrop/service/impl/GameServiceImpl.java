package dev.hieplp.telegram.bot.etherdrop.service.impl;

import com.google.inject.Inject;
import dev.hieplp.telegram.bot.common.constants.StatusCode;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import dev.hieplp.telegram.bot.common.util.ThreadUtil;
import dev.hieplp.telegram.bot.common.util.WebUtil;
import dev.hieplp.telegram.bot.etherdrop.common.enums.OrderPeriodStatus;
import dev.hieplp.telegram.bot.etherdrop.common.enums.QuestStatus;
import dev.hieplp.telegram.bot.etherdrop.common.model.*;
import dev.hieplp.telegram.bot.etherdrop.common.util.HeaderUtil;
import dev.hieplp.telegram.bot.etherdrop.common.util.RequestUtil;
import dev.hieplp.telegram.bot.etherdrop.service.GameService;
import dev.hieplp.telegram.bot.etherdrop.service.ProfileService;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import java.time.Duration;
import java.util.List;
import java.util.Set;


@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class GameServiceImpl implements GameService {

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Static fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    //
    private static final String API_URL = "https://api.miniapp.dropstab.com/api";

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Private fields
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    private final Vertx vertx;

    private final Config config;

    private final ProfileService profileService;

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Login
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public Future<Profile> login(String id) {
        log.info("Login: {}", id);

        // Get profile
        var profile = profileService.get(id);

        // Check if access token is valid
        if (profile.isAccessTokenValid()) {
            log.debug("Profile is valid: {}", profile.getId());
            return Future.succeededFuture(profile);
        }

        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();
            payload.put("webAppData", profile.getQueryId());

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/auth/login";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.trace("Login successfully: {}", buffer);

                        var data = RequestUtil.toData(buffer);

                        var jwt = data.getJsonObject("jwt");

                        // Access token
                        var access = jwt.getJsonObject("access");
                        var accessToken = access.getString("token");
                        profile.setAccessToken(accessToken);
                        profile.setAccessExpiredAt(System.currentTimeMillis() + Duration.ofHours(6).toMillis());

                        // Refresh token
                        var refresh = jwt.getJsonObject("refresh");
                        var refreshToken = refresh.getString("token");
                        profile.setRefreshToken(refreshToken);
                        profile.setRefreshExpiredAt(System.currentTimeMillis() + Duration.ofHours(12).toMillis());

                        // Save profile
                        this.profileService.save(profile);

                        promise.complete(profile);
                    })
                    .onFailure(throwable -> {
                        log.error("Login failed", throwable);

                        var res = new BaseResponse(throwable.getMessage());
                        if (StatusCode.FORBIDDEN.equals(res.getStatusCode())) {
                            log.warn("Profile: {} is unauthorized", profile.getId());
                            this.profileService.delete(profile.getId());
                        }

                        promise.fail(throwable);
                    });
        });
    }


    private Future<UserInfo> getUserInfo(Profile profile) {
        log.info("Get user info: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = API_URL + "/user/current";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.trace("Get user info successfully: {}", buffer);
                        var userInfo = new UserInfo(buffer.toJsonObject());
                        promise.complete(userInfo);
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Daily bonus
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimWelcomeBonus(String id) {
        log.info("Claim welcome bonus for profile: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Get welcome bonus information
        var userInfo = Future.await(this.getUserInfo(profile));

        // Check if welcome bonus is claimed
        if (userInfo.isWelcomeBonusReceived()) {
            log.debug("Welcome bonus is already claimed: {}", profile.getId());
            return;
        }

        // Claim welcome bonus
        Future.await(this.claimWelcomeBonus(profile));

        log.info("Claim welcome bonus for profile: {} successfully", profile.getId());
    }

    private Future<Void> claimWelcomeBonus(Profile profile) {
        log.info("Claim welcome bonus: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/bonus/welcomeBonus";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim welcome bonus successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Daily bonus
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimDailyBonus(String id) {
        log.info("Claim daily bonus for profile: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Get daily bonus information
        var dailyBonus = Future.await(this.getDailyBonus(profile));

        // Check if daily bonus is claimed
        if (!dailyBonus.isResult()) {
            log.debug("Daily bonus is already claimed: {}", profile.getId());
            return;
        }

        log.info("Claim daily bonus for profile: {} successfully", profile.getId());
    }


    private Future<DailyBonusInfo> getDailyBonus(Profile profile) {
        log.info("Get daily bonus: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/bonus/dailyBonus";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Get daily bonus successfully: {}", buffer);
                        var dailyBonusInfo = new DailyBonusInfo(buffer.toJsonObject());
                        promise.complete(dailyBonusInfo);
                    })
                    .onFailure(promise::fail);
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Tasks
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void claimTasks(String id) {
        log.info("Claim tasks: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Get tasks
        var tasks = Future.await(this.getTasks(profile));

        // Claim tasks
        tasks.forEach(task -> {
            log.debug("Process task: {} for profile: {}", task.getName(), profile.getId());
            task.getQuests().forEach(quest -> {
                switch (quest.getStatus()) {
                    case QuestStatus.NEW -> {
                        var claimable = quest.isClaimAllowed();

                        if (!claimable) {
                            claimable = Future.await(this.verifyQuest(profile, quest));
                            log.debug("Quest is verified: {}. Wait 10s.", quest.getName());
                            ThreadUtil.sleep(10);
                        }

                        if (claimable) {
                            Future.await(this.claimQuest(profile, quest));
                            log.debug("Quest is claimed: {}. Wait 10s.", quest.getName());
                        }
                    }
                    case QuestStatus.VERIFICATION -> {
                        log.debug("Quest is in verification: {}. Wait 10s.", quest.getName());
                        ThreadUtil.sleep(10);
                    }
                    default -> log.debug("Quest is already claimed: {}", quest.getName());
                }
            });
        });

        log.info("Claim tasks for profile: {} successfully", profile.getId());
    }


    private Future<List<Task>> getTasks(Profile profile) {
        log.info("Get tasks: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = API_URL + "/quest";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.trace("Get tasks successfully: {}", buffer);
                        var tasks = buffer.toJsonArray().stream()
                                .map(JsonObject.class::cast)
                                .map(Task::new)
                                .toList();
                        promise.complete(tasks);
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Boolean> verifyQuest(Profile profile, Quest quest) {
        log.info("Verify quest: {} for profile: {}", quest.getName(), profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/quest/" + quest.getId() + "/verify";

            // Send request
            WebUtil.put(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Verify quest successfully: {}", buffer);
                        promise.complete(true);
                    })
                    .onFailure(throwable -> {
                        log.error("Verify quest failed", throwable);

                        var res = new BaseResponse(throwable.getMessage());
                        if (StatusCode.BAD_REQUEST.equals(res.getStatusCode())) {
                            log.warn("Quest: {} is not verified", quest.getName());
                            promise.complete(false);
                        }

                        promise.fail(throwable);
                    });
        });
    }

    private Future<Void> claimQuest(Profile profile, Quest quest) {
        log.info("Claim quest: {} for profile: {}", quest.getName(), profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/quest/" + quest.getId() + "/claim";

            // Send request
            WebUtil.put(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim quest successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(throwable -> {
                        log.error("Claim quest failed", throwable);

                        var res = new BaseResponse(throwable.getMessage());
                        if (StatusCode.BAD_REQUEST.equals(res.getStatusCode())) {
                            log.warn("Quest: {} is not claimed", quest.getName());
                            promise.complete();
                            return;
                        } else if (StatusCode.NOT_FOUND.equals(res.getStatusCode())) {
                            log.warn("Quest: {} is not found", quest.getName());
                            promise.complete();
                            return;
                        }

                        promise.fail(throwable);
                    });
        });
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~ Place orders
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    @Override
    public void placeOrders(String id) {
        log.info("Place orders: {}", id);

        // Login
        var profile = Future.await(this.login(id));

        // Get order information
        var orderInfo = Future.await(this.getOrderInfo(profile));

        var CLAIMABLE_STATUS = Set.of(OrderPeriodStatus.NOT_WIN, OrderPeriodStatus.CLAIM_AVAILABLE);

        // Place orders
        orderInfo.getPeriods().forEach(orderPeriod -> {
            // Check if order period is pending
            if (OrderPeriodStatus.PENDING.equals(orderPeriod.getStatus())) {
                log.debug("Order period is pending: {}. Wait next time.", orderPeriod.getId());
                return;
            }

            // Claim previous order period
            if (CLAIMABLE_STATUS.contains(orderPeriod.getStatus())) {
                Future.await(this.claimOrderPeriod(profile, orderPeriod));
                log.debug("Order period is claimed: {}. Wait 10s.", orderPeriod.getId());
                ThreadUtil.sleep(10);
            }

            // Check if order period is finished
            if (orderPeriod.getSecondsToFinish() > 0) {
                log.debug("Order period is not finished: {}. Wait next time.", orderPeriod.getId());
                return;
            }

            // Create new order
            Future.await(this.createOrderPeriod(profile, orderPeriod));
            log.debug("Order period is created: {}. Wait 10s.", orderPeriod.getId());
            ThreadUtil.sleep(10);
        });

        log.info("Place orders for profile: {} successfully", profile.getId());
    }

    private Future<OrderInfo> getOrderInfo(Profile profile) {
        log.info("Get order info: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = API_URL + "/order";

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.trace("Get order info successfully: {}", buffer);
                        var orderInfo = new OrderInfo(buffer.toJsonObject());
                        promise.complete(orderInfo);
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> createOrderPeriod(Profile profile, OrderPeriod period) {
        log.info("Create order period: {} for profile: {}", period.getId(), profile.getId());

        // Calculate trade type
        var tradeType = this.calculateTradeType(profile);

        //
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();
            payload.put("periodId", period.getId());
            payload.put("coinId", config.getPlaceOrderConfig().getCoin());
            payload.put("short", "Short".equalsIgnoreCase(tradeType));

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare URL
            var url = API_URL + "/order";

            // Send request
            WebUtil.post(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Create order period successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<Void> claimOrderPeriod(Profile profile, OrderPeriod period) {
        log.info("Claim order period: {} for profile: {}", period.getId(), profile.getId());
        return Future.future(promise -> {
            // Prepare payload
            var payload = new JsonObject();

            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile, payload);

            // Prepare claim type
            var claimType = OrderPeriodStatus.CLAIM_AVAILABLE.equals(period.getStatus()) ? "claim" : "markUserChecked";

            // Prepare URL
            var url = API_URL + "/order/" + period.getOrderId() + "/" + claimType;

            // Send request
            WebUtil.put(vertx, url, profile, headers, payload)
                    .onSuccess(buffer -> {
                        log.debug("Claim order period successfully: {}", buffer);
                        promise.complete();
                    })
                    .onFailure(promise::fail);
        });
    }

    private Future<CoinStat> getCoinStat(Profile profile) {
        log.info("Get coin stat: {}", profile.getId());
        return Future.future(promise -> {
            // Prepare headers
            var headers = HeaderUtil.getHeaders(profile);

            // Prepare URL
            var url = API_URL + "/order/coinStats/" + config.getPlaceOrderConfig().getCoin();

            // Send request
            WebUtil.get(vertx, url, profile, headers)
                    .onSuccess(buffer -> {
                        log.trace("Get coin stat successfully: {}", buffer);
                        promise.complete(new CoinStat(buffer.toJsonObject()));
                    })
                    .onFailure(promise::fail);
        });
    }

    private String calculateTradeType(Profile profile) {
        log.info("Calculate trade type: {}", profile.getId());

        // Config
        var placeOrderConfig = config.getPlaceOrderConfig();
        if (ObjectUtils.isNotEmpty(placeOrderConfig.getTradeType())) {
            log.debug("Trade type is configured: {}", placeOrderConfig.getTradeType());
            return placeOrderConfig.getTradeType();
        }

        // Get coin stat
        var coinStat = Future.await(this.getCoinStat(profile));
        return coinStat.getChange1h() < 0 ? "Short" : "Long";
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    // ~~
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
}
