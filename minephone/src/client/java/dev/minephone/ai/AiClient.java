package dev.minephone.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import dev.minephone.client.Store;
import dev.minephone.settings.PhoneSettings;
import net.minecraft.client.Minecraft;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/** Talks to any OpenAI style chat completions API. */
public final class AiClient {
    public record Turn(String role, String content) {}

    private static final String SYSTEM = "You are a phone assistant inside Minecraft Java Edition 26.2. "
            + "Help with crafting, mobs, redstone, enchanting, commands and survival. Keep answers short. "
            + "Say when you are not sure a detail is right for this version.";
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    public static List<Turn> history = new ArrayList<>();
    public static boolean waiting;
    public static String error = "";

    public static void load() {
        history = Store.load("ai_history.json", new TypeToken<ArrayList<Turn>>() {}.getType(), new ArrayList<>());
    }

    public static void clear() {
        history.clear();
        error = "";
        Store.save("ai_history.json", history);
    }

    public static boolean ask(String question) {
        if (waiting) return false;
        String env = System.getenv("MINEPHONE_API_KEY");
        String key = env != null && !env.isBlank() ? env : PhoneSettings.data().apiKey;
        if (key.isBlank()) {
            error = "Add an API key in Setup";
            return false;
        }
        HttpRequest request;
        try {
            JsonArray messages = new JsonArray();
            messages.add(message("system", SYSTEM));
            for (int i = Math.max(0, history.size() - 20); i < history.size(); i++) {
                messages.add(message(history.get(i).role(), history.get(i).content()));
            }
            messages.add(message("user", question));
            JsonObject body = new JsonObject();
            body.addProperty("model", PhoneSettings.data().apiModel);
            body.add("messages", messages);
            request = HttpRequest.newBuilder(URI.create(PhoneSettings.data().apiUrl))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + key)
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                    .build();
        } catch (IllegalArgumentException e) {
            error = "Bad API URL or key";
            return false;
        }
        waiting = true;
        error = "";
        history.add(new Turn("user", question));
        HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .whenComplete((response, failure) -> Minecraft.getInstance().execute(() -> finish(response, failure)));
        return true;
    }

    private static JsonObject message(String role, String content) {
        JsonObject o = new JsonObject();
        o.addProperty("role", role);
        o.addProperty("content", content);
        return o;
    }

    private static void finish(HttpResponse<String> response, Throwable failure) {
        waiting = false;
        if (failure != null) error = "Connection failed";
        else if (response.statusCode() == 401) error = "API key rejected";
        else if (response.statusCode() == 429) error = "Rate or quota limit hit";
        else if (response.statusCode() / 100 != 2) error = "API error " + response.statusCode();
        else {
            try {
                String reply = JsonParser.parseString(response.body()).getAsJsonObject()
                        .getAsJsonArray("choices").get(0).getAsJsonObject()
                        .getAsJsonObject("message").get("content").getAsString();
                history.add(new Turn("assistant", reply.replace("§", "")));
                while (history.size() > 100) history.remove(0);
                Store.save("ai_history.json", history);
                return;
            } catch (RuntimeException e) {
                error = "Could not read the reply";
            }
        }
        if (!history.isEmpty() && history.get(history.size() - 1).role().equals("user")) {
            history.remove(history.size() - 1);
        }
    }
}
