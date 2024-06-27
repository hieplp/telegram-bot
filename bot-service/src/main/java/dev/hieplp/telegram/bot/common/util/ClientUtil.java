package dev.hieplp.telegram.bot.common.util;

import dev.hieplp.telegram.bot.common.model.CommonProfile;
import io.vertx.core.Vertx;
import io.vertx.ext.web.client.WebClient;
import io.vertx.ext.web.client.WebClientOptions;
import org.apache.commons.lang3.ObjectUtils;

public class ClientUtil {
    public static WebClient getWebClient(Vertx vertx, CommonProfile profile) {
        var webClientOptions = new WebClientOptions();
        webClientOptions.setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36 Edg/125.0.0.0");
        webClientOptions.setDecompressionSupported(true);
        if (ObjectUtils.isNotEmpty(profile.getProxy())) {
            webClientOptions.setProxyOptions(profile.getProxy().toProxyOptions());
        }
        return WebClient.create(vertx, webClientOptions);
    }


}
