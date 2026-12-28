package dev.minephone.messages;

import com.google.gson.reflect.TypeToken;
import dev.minephone.client.Notify;
import dev.minephone.client.Store;
import dev.minephone.networking.Payloads;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** History kept on your PC, one file per server or world. */
public final class MessageStore {
    public record Line(boolean mine, String text) {}

    public static final class Thread {
        public String name = "";
        public int unread;
        public List<Line> lines = new ArrayList<>();
    }

    private static Map<String, Thread> threads = new LinkedHashMap<>();
    private static String file;
    public static String lastError = "";

    public static void load() {
        Minecraft mc = Minecraft.getInstance();
        String key = "local";
        if (mc.getCurrentServer() != null) key = mc.getCurrentServer().ip;
        else if (mc.getSingleplayerServer() != null) key = "world_" + mc.getSingleplayerServer().getWorldData().getLevelName();
        file = "messages_" + key.replaceAll("[^A-Za-z0-9._]", "_") + ".json";
        threads = Store.load(file, new TypeToken<LinkedHashMap<String, Thread>>() {}.getType(), new LinkedHashMap<>());
    }

    public static void clear() {
        threads = new LinkedHashMap<>();
        file = null;
    }

    public static Map<String, Thread> threads() { return threads; }

    public static Thread thread(UUID id) { return threads.get(id.toString()); }

    public static void receive(Payloads.Message m) {
        if (!m.error().isEmpty()) {
            lastError = m.error();
            Notify.toast("Message not sent", m.error());
            return;
        }
        Thread t = threads.computeIfAbsent(m.peer().toString(), k -> new Thread());
        if (!m.name().isEmpty()) t.name = m.name();
        t.lines.add(new Line(!m.incoming(), m.text()));
        while (t.lines.size() > 200) t.lines.remove(0);
        if (m.incoming()) {
            boolean reading = Minecraft.getInstance().gui.screen() instanceof ChatScreen chat && chat.peer().equals(m.peer());
            if (!reading) {
                t.unread++;
                Notify.toast(m.name(), m.text());
            }
        } else {
            lastError = "";
        }
        save();
    }

    public static void markRead(UUID id) {
        Thread t = thread(id);
        if (t != null && t.unread > 0) {
            t.unread = 0;
            save();
        }
    }

    public static int unreadTotal() { return threads.values().stream().mapToInt(t -> t.unread).sum(); }

    private static void save() {
        if (file != null) Store.save(file, threads);
    }
}
