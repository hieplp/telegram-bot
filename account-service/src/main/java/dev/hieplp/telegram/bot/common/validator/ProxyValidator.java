package dev.hieplp.telegram.bot.common.validator;

import dev.hieplp.telegram.bot.common.exception.BadRequestException;
import org.apache.commons.lang3.ObjectUtils;

public class ProxyValidator {
    public static void checkHost(String host) {
        if (ObjectUtils.isEmpty(host)) {
            throw new BadRequestException("Host is required");
        }

        // Check if host is an IP address
        // Proxy is only support IP address
        if (!host.matches("^(?:[0-9]{1,3}\\.){3}[0-9]{1,3}$")) {
            throw new BadRequestException("Invalid host format");
        }
    }

    public static void checkPort(Integer port) {
        if (ObjectUtils.isEmpty(port)) {
            throw new BadRequestException("Port is required");
        }

        if (port < 0 || port > 65535) {
            throw new BadRequestException("Invalid port");
        }
    }
}
