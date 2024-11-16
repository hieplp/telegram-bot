package dev.hieplp.telegram.bot.blum.common.util.payload;

import io.vertx.core.Future;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class PayloadUtil {

    private static final String NODE_PATH = "/usr/bin/node"; // Update this with the actual path to the Node.js executable

    public static Future<String> getPayload(String gameId, int points, int freeze) {
        return Future.future(promise -> {
            try {
                ProcessBuilder processBuilder = new ProcessBuilder(
                        NODE_PATH,
                        "src/main/java/dev/hieplp/telegram/bot/blum/common/util/payload/blum.mjs",
                        gameId,
                        String.valueOf(points),
                        String.valueOf(freeze)
                );
                processBuilder.redirectErrorStream(true);
                Process process = processBuilder.start();

                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    StringBuilder output = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        output.append(line);
                    }
                    process.waitFor();
                    promise.complete(output.toString().trim());
                }
            } catch (Exception e) {
                promise.fail(new RuntimeException("Failed to get payload", e));
            }
        });
    }
}
