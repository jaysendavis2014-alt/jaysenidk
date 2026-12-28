package dev.minephone.contacts;

import com.google.gson.reflect.TypeToken;
import dev.minephone.client.Store;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public final class ContactStore {
    public record Contact(UUID id, String name) {}

    private static List<Contact> contacts = new ArrayList<>();

    public static void load() {
        contacts = Store.load("contacts.json", new TypeToken<ArrayList<Contact>>() {}.getType(), new ArrayList<>());
    }

    public static List<Contact> all() {
        return contacts.stream().sorted(Comparator.comparing(c -> c.name().toLowerCase())).toList();
    }

    public static boolean has(UUID id) { return contacts.stream().anyMatch(c -> c.id().equals(id)); }

    public static void add(Contact contact) {
        if (!has(contact.id())) {
            contacts.add(contact);
            Store.save("contacts.json", contacts);
        }
    }

    public static void remove(UUID id) {
        contacts.removeIf(c -> c.id().equals(id));
        Store.save("contacts.json", contacts);
    }

    /** Everyone online except you. */
    public static List<Contact> online() {
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener connection = mc.getConnection();
        List<Contact> list = new ArrayList<>();
        if (connection == null || mc.player == null) return list;
        for (PlayerInfo info : connection.getOnlinePlayers()) {
            if (!info.getProfile().id().equals(mc.player.getUUID())) {
                list.add(new Contact(info.getProfile().id(), info.getProfile().name()));
            }
        }
        list.sort(Comparator.comparing(c -> c.name().toLowerCase()));
        return list;
    }

    public static boolean isOnline(UUID id) { return online().stream().anyMatch(c -> c.id().equals(id)); }
}
