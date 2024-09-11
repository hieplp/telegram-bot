package dev.hieplp.telegram.bot.common.model;

import io.netty.util.internal.StringUtil;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BaseResponse {
    private int statusCode;
    private Buffer body;

    public BaseResponse(String res) {
        try {
            var base = new JsonObject(res);
            this.statusCode = base.getInteger("statusCode");
            this.body = Buffer.buffer(base.getString("body"));
        } catch (Exception e) {
            this.statusCode = 500;
            this.body = Buffer.buffer(e.getMessage());
        }
    }

    public String toString() {
        return new JsonObject()
                .put("statusCode", this.statusCode)
                .put("body", Objects.toString(this.body, StringUtil.EMPTY_STRING))
                .toString();
    }
}
