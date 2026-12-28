package dev.minephone.messages;

import dev.minephone.contacts.ContactsScreen;
import dev.minephone.screen.PhoneScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ThreadsScreen extends PhoneScreen {
    private int offset;

    public ThreadsScreen() { super("Messages"); }

    @Override
    protected void drawApp(GuiGraphicsExtractor g) {
        button(g, 10, 28, 110, "New message", BLUE, () -> open(new ContactsScreen()));
        List<Map.Entry<String, MessageStore.Thread>> list = new ArrayList<>(MessageStore.threads().entrySet());
        offset = Math.max(0, Math.min(offset, list.size() - 6));
        for (int i = offset; i < Math.min(list.size(), offset + 6); i++) {
            UUID id = UUID.fromString(list.get(i).getKey());
            MessageStore.Thread t = list.get(i).getValue();
            int y = 50 + (i - offset) * 27;
            g.fill(10, y, 120, y + 25, 0x40808080);
            text(g, fit(t.name, 90), 14, y + 3, textColor());
            if (!t.lines.isEmpty()) text(g, fit(t.lines.get(t.lines.size() - 1).text(), 100), 14, y + 14, 0xFF888888);
            if (t.unread > 0) {
                g.fill(105, y + 2, 118, y + 13, RED);
                g.centeredText(font, "" + Math.min(9, t.unread), 111, y + 4, 0xFFFFFFFF);
            }
            spot(10, y, 110, 25, () -> open(new ChatScreen(id, t.name)));
        }
    }

    @Override
    protected void scroll(int amount) { offset += amount; }
}
