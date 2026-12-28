package dev.minephone.messages;

import dev.minephone.networking.ClientNet;
import dev.minephone.networking.Payloads;
import dev.minephone.screen.PhoneScreen;
import dev.minephone.screen.TextField;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ChatScreen extends PhoneScreen {
    private record Row(boolean mine, String text) {}

    private final UUID peer;
    private final TextField input = new TextField("Message", Payloads.MAX_TEXT);
    private int back;

    public ChatScreen(UUID peer, String name) {
        super(name);
        this.peer = peer;
        focus = input;
        MessageStore.lastError = "";
    }

    public UUID peer() { return peer; }

    @Override
    protected void drawApp(GuiGraphicsExtractor g) {
        MessageStore.markRead(peer);
        List<Row> rows = new ArrayList<>();
        MessageStore.Thread t = MessageStore.thread(peer);
        if (t != null) {
            for (MessageStore.Line line : t.lines) {
                for (String s : wrap(line.text(), 90)) rows.add(new Row(line.mine(), s));
            }
        }
        int shown = 14;
        back = Math.max(0, Math.min(back, rows.size() - shown));
        int start = Math.max(0, rows.size() - shown - back);
        for (int i = start; i < Math.min(rows.size(), start + shown); i++) {
            Row row = rows.get(i);
            int w = font.width(row.text()) + 6, y = 30 + (i - start) * 11;
            int x = row.mine() ? 120 - w : 10;
            g.fill(x, y, x + w, y + 11, row.mine() ? BLUE : GREY);
            text(g, row.text(), x + 3, y + 2, 0xFFFFFFFF);
        }
        text(g, fit(MessageStore.lastError, 110), 10, 185, RED);
        field(g, input, 8, 196, 88);
        button(g, 98, 196, 24, ">", BLUE, this::submit);
    }

    @Override
    protected void submit() {
        focus = input;
        if (input.value.isBlank()) return;
        if (!ClientNet.serverHasPhone()) {
            MessageStore.lastError = "Server has no phone";
            return;
        }
        ClientPlayNetworking.send(new Payloads.SendMessage(peer, input.value));
        input.value = "";
        back = 0;
    }

    @Override
    protected void scroll(int amount) { back -= amount; }
}
