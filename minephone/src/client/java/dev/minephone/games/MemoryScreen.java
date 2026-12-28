package dev.minephone.games;

import dev.minephone.screen.PhoneScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MemoryScreen extends PhoneScreen {
    private final List<Integer> cards = new ArrayList<>();
    private final boolean[] solved = new boolean[16];
    private int first = -1, second = -1, moves;
    private long hideAt;

    public MemoryScreen() {
        super("Memory");
        reset();
    }

    private void reset() {
        cards.clear();
        for (int i = 0; i < 16; i++) cards.add(i / 2);
        Collections.shuffle(cards);
        java.util.Arrays.fill(solved, false);
        first = second = -1;
        moves = 0;
    }

    private void flip(int i) {
        if (second >= 0 || solved[i] || i == first) return;
        if (first < 0) { first = i; return; }
        second = i;
        moves++;
        if (cards.get(first).equals(cards.get(second))) {
            solved[first] = solved[second] = true;
            first = second = -1;
        } else {
            hideAt = Util.getMillis() + 800;
        }
    }

    @Override
    public void tick() {
        if (second >= 0 && Util.getMillis() >= hideAt) first = second = -1;
    }

    @Override
    protected void drawApp(GuiGraphicsExtractor g) {
        boolean all = true;
        for (int i = 0; i < 16; i++) {
            int x = 11 + i % 4 * 28, y = 34 + i / 4 * 28, card = i;
            boolean up = solved[i] || i == first || i == second;
            all &= solved[i];
            g.fill(x, y, x + 25, y + 25, solved[i] ? GREEN : up ? BLUE : GREY);
            g.centeredText(font, up ? String.valueOf((char) ('A' + cards.get(i))) : "?", x + 12, y + 8, 0xFFFFFFFF);
            spot(x, y, 25, 25, () -> flip(card));
        }
        g.centeredText(font, (all ? "Done in " : "Moves ") + moves, W / 2, 154, textColor());
        button(g, 35, 174, 60, "New game", BLUE, this::reset);
    }
}
