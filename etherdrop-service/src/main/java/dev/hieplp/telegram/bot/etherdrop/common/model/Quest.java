package dev.hieplp.telegram.bot.etherdrop.common.model;

import io.vertx.core.json.JsonObject;
import lombok.Data;

@Data
public class Quest {

    private String id;
    private String name;
    private String status;
    private boolean claimAllowed;

    public Quest(JsonObject js) {
        this.id = js.getString("id");
        this.name = js.getString("name");
        this.status = js.getString("status");

        var claimAllowedStr = js.getString("claimAllowed");
        if (claimAllowedStr != null) {
            this.claimAllowed = Boolean.parseBoolean(claimAllowedStr);
        }
    }
}
