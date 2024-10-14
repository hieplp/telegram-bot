package dev.hieplp.telegram.bot.common.util;

import dev.hieplp.telegram.bot.common.model.BaseProfile;
import dev.hieplp.telegram.bot.common.model.BaseResponse;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.WebClient;
import io.vertx.ext.web.client.WebClientOptions;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

@Slf4j
public class WebUtil {

    public static WebClient getWebClient(Vertx vertx, BaseProfile profile) {
        final var options = new WebClientOptions();
        options.setDecompressionSupported(true);

        if (Objects.nonNull(profile.getProxy())) {
            options.setProxyOptions(profile.getProxy().toProxyOptions());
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

    public static Future<Buffer> put(Vertx vertx,
                                     String url,
                                     BaseProfile profile,
                                     MultiMap headers,
                                     JsonObject body) {
        return put(vertx, url, profile, headers, Buffer.buffer(body.toString()));
    }

    public static Future<Buffer> put(Vertx vertx,
                                     String url,
                                     BaseProfile profile,
                                     MultiMap headers,
                                     Buffer body) {
        log.debug("Send PUT request with url : {}, profile: {}, headers: {} and body: {}", url, profile, headers, body);
        return Future.future(promise -> {
            getWebClient(vertx, profile)
                    .putAbs(url)
                    .putHeaders(headers)
                    .sendBuffer(body)
                    .onSuccess(res -> {
                        log.debug("PUT - {} returned: {} with response: {}", url, res.statusCode(), res.body());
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
