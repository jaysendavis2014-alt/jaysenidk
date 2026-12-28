package dev.minephone.ai;

import dev.minephone.screen.PhoneScreen;
import dev.minephone.screen.TextField;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

public class AiScreen extends PhoneScreen {
    private record Row(int color, String text) {}

    private final TextField input = new TextField("Ask anything", 300);
    private int back;

    public AiScreen() {
        super("AI");
        focus = input;
    }

    @Override
    protected void drawApp(GuiGraphicsExtractor g) {
        List<Row> rows = new ArrayList<>();
        for (AiClient.Turn turn : AiClient.history) {
            int color = turn.role().equals("user") ? BLUE : textColor();
            for (String s : wrap(turn.content(), 112)) rows.add(new Row(color, s));
            rows.add(new Row(0, ""));
        }
        int shown = 14;
        back = Math.max(0, Math.min(back, rows.size() - shown));
        int start = Math.max(0, rows.size() - shown - back);
        for (int i = start; i < Math.min(rows.size(), start + shown); i++) {
            text(g, rows.get(i).text(), 9, 28 + (i - start) * 10, rows.get(i).color());
        }
        text(g, fit(AiClient.waiting ? "Thinking..." : AiClient.error, 80), 9, 174, AiClient.waiting ? GREY : RED);
        button(g, 92, 171, 30, "Clear", GREY, () -> { if (!AiClient.waiting) AiClient.clear(); });
        field(g, input, 8, 193, 88);
        button(g, 98, 193, 24, ">", BLUE, this::submit);
    }

    @Override
    protected void submit() {
        focus = input;
        if (!input.value.isBlank() && AiClient.ask(input.value.trim())) {
            input.value = "";
            back = 0;
        }
    }

    @Override
    protected void scroll(int amount) { back -= amount; }
}
