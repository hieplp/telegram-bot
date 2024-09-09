package dev.hieplp.telegram.bot.common.util;

import dev.hieplp.telegram.bot.common.model.BaseProfile;
import dev.hieplp.telegram.bot.common.model.BaseProxy;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.WebClient;
import io.vertx.ext.web.client.WebClientOptions;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

import static dev.hieplp.telegram.bot.common.verticle.BaseVerticle.PROXIES;

@Slf4j
public class WebUtil {

    private static BaseProxy getProxy(String id) {
        return PROXIES.get(id);
    }

    private static boolean isProxyEnabled(String proxyId) {
        return ObjectUtils.isNotEmpty(proxyId) && PROXIES.containsKey(proxyId);
    }

    public static WebClient getWebClient(Vertx vertx, BaseProfile profile) {
        final var options = new WebClientOptions();
        options.setDecompressionSupported(true);

        if (isProxyEnabled(profile.getProxyId())) {
            final var proxy = getProxy(profile.getProxyId());
            options.setProxyOptions(proxy.toProxyOptions());
        }

        return WebClient.create(vertx, options);
    }

    public static Future<Buffer> get(Vertx vertx,
                                     String url,
                                     BaseProfile profile,
                                     MultiMap headers) {
        return Future.future(promise -> {
            getWebClient(vertx, profile)
                    .getAbs(url)
                    .putHeaders(headers)
                    .send()
                    .onSuccess(res -> {
                        log.debug("GET - {} returned: {} with response: {}", url, res.statusCode(), res.body());
                        if (isStatusCodeValid(res.statusCode())) {
                            promise.complete(res.body());
                        } else {
                            promise.fail(BaseResponse.builder()
                                    .body(res.body())
                                    .statusCode(res.statusCode())
                                    .build()
                                    .toString()
                            );
                        }
                    })
                    .onFailure(promise::fail);
        });
    }

    public static Future<Buffer> post(Vertx vertx,
                                      String url,
                                      BaseProfile profile,
                                      MultiMap headers,
                                      JsonObject body) {
        return post(vertx, url, profile, headers, Buffer.buffer(body.toString()));
    }

    public static Future<Buffer> post(Vertx vertx,
                                      String url,
                                      BaseProfile profile,
                                      MultiMap headers,
                                      Buffer body) {
        log.debug("Send POST request with url : {}, profile: {}, headers: {} and body: {}", url, profile, headers, body);
        return Future.future(promise -> {
            getWebClient(vertx, profile)
                    .postAbs(url)
                    .putHeaders(headers)
                    .sendBuffer(body)
                    .onSuccess(res -> {
                        log.debug("POST - {} returned: {} with response: {}", url, res.statusCode(), res.body());
                        if (isStatusCodeValid(res.statusCode())) {
                            promise.complete(res.body());
                        } else {
                            promise.fail(BaseResponse.builder()
                                    .body(res.body())
                                    .statusCode(res.statusCode())
                                    .build()
                                    .toString()
                            );
                        }
                    })
                    .onFailure(promise::fail);
        });
    }

    public static Future<Buffer> patch(Vertx vertx,
                                       String url,
                                       BaseProfile profile,
                                       MultiMap headers,
                                       JsonObject body) {
        return patch(vertx, url, profile, headers, Buffer.buffer(body.toString()));
    }

    public static Future<Buffer> patch(Vertx vertx,
                                       String url,
                                       BaseProfile profile,
                                       MultiMap headers,
                                       Buffer body) {
        log.debug("Send PATCH request with url : {}, profile: {}, headers: {} and body: {}", url, profile, headers, body);
        return Future.future(promise -> {
            getWebClient(vertx, profile)
                    .patchAbs(url)
                    .putHeaders(headers)
                    .sendBuffer(body)
                    .onSuccess(res -> {
                        log.debug("PATCH - {} returned: {} with response: {}", url, res.statusCode(), res.body());
                        if (isStatusCodeValid(res.statusCode())) {
                            promise.complete(res.body());
                        } else {
                            promise.fail(BaseResponse.builder()
                                    .body(res.body())
                                    .statusCode(res.statusCode())
                                    .build()
                                    .toString()
                            );
                        }
                    })
                    .onFailure(promise::fail);
        });
    }


    private static boolean isStatusCodeValid(int statusCode) {
        return statusCode >= 200 && statusCode < 300;
    }
}
