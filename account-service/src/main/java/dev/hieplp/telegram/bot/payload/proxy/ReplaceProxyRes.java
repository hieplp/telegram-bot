package dev.hieplp.telegram.bot.payload.proxy;

public record ReplaceProxyRes(
        String oldHost,
        String host,
        int port,
        String username,
        String password,
        String status
) {
    public ReplaceProxyRes(ReplaceProxyReq req, String status) {
        this(req.oldHost(), req.host(), req.port(), req.username(), req.password(), status);
    }
}
