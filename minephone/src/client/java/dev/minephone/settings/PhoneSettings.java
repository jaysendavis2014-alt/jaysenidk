package dev.minephone.settings;

import dev.minephone.client.Store;

import java.util.HashSet;
import java.util.Set;

public final class PhoneSettings {
    public static final class Data {
        public boolean dark = true;
        public boolean notifications = true;
        public int volume = 80;
        public String wallpaper = "color:0";
        public String apiUrl = "https://api.openai.com/v1/chat/completions";
        public String apiModel = "gpt-4o-mini";
        public String apiKey = "";
        public Set<String> installed = new HashSet<>();
        public int snakeBest, flappyBest;
    }

    private static Data data = new Data();

    public static Data data() { return data; }

    public static void load() {
        data = Store.load("settings.json", Data.class, new Data());
        data.volume = Math.max(0, Math.min(100, data.volume));
        if (data.installed == null) data.installed = new HashSet<>();
    }

    public static void save() { Store.save("settings.json", data); }
}
