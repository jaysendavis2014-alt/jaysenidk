package dev.minephone.games;

import dev.minephone.screen.PhoneScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.Random;

public class MinesweeperScreen extends PhoneScreen {
    private static final int SIZE = 9, MINES = 10, CELL = 12, OX = 11, OY = 40;
    private final boolean[] mine = new boolean[SIZE * SIZE], open = new boolean[SIZE * SIZE], flag = new boolean[SIZE * SIZE];
    private final Random random = new Random();
    private boolean placed, dead, flagMode;

    public MinesweeperScreen() { super("Mines"); }

    private void reset() {
        for (int i = 0; i < mine.length; i++) mine[i] = open[i] = flag[i] = false;
        placed = dead = false;
    }

    private void place(int safe) {
        int left = MINES;
        while (left > 0) {
            int i = random.nextInt(mine.length);
            if (!mine[i] && i != safe) {
                mine[i] = true;
                left--;
            }
        }
        placed = true;
    }

    private int near(int i) {
        int n = 0;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                int x = i % SIZE + dx, y = i / SIZE + dy;
                if (x >= 0 && y >= 0 && x < SIZE && y < SIZE && mine[y * SIZE + x]) n++;
            }
        }
        return n;
    }

    private void reveal(int i) {
        if (open[i] || flag[i]) return;
        open[i] = true;
        if (mine[i]) { dead = true; return; }
        if (near(i) != 0) return;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                int x = i % SIZE + dx, y = i / SIZE + dy;
                if (x >= 0 && y >= 0 && x < SIZE && y < SIZE) reveal(y * SIZE + x);
            }
        }
    }

    private boolean won() {
        for (int i = 0; i < mine.length; i++) if (!mine[i] && !open[i]) return false;
        return placed;
    }

    private void click(int i, boolean flagging) {
        if (dead || won() || open[i]) return;
        if (flagging) { flag[i] = !flag[i]; return; }
        if (!placed) place(i);
        reveal(i);
    }

    @Override
    protected void drawApp(GuiGraphicsExtractor g) {
        for (int i = 0; i < mine.length; i++) {
            int x = OX + i % SIZE * CELL, y = OY + i / SIZE * CELL, cell = i;
            boolean showMine = dead && mine[i];
            g.fill(x, y, x + CELL - 1, y + CELL - 1, showMine ? RED : open[i] ? 0xFFD1D5DB : GREY);
            String label = showMine ? "*" : flag[i] ? "F" : open[i] && near(i) > 0 ? "" + near(i) : "";
            text(g, label, x + 3, y + 2, open[i] ? 0xFF111111 : 0xFFFFFFFF);
            spot(x, y, CELL, CELL, () -> click(cell, flagMode));
        }
        g.centeredText(font, dead ? "Boom" : won() ? "You win" : "Right click flags", W / 2, 154, textColor());
        button(g, 10, 172, 52, flagMode ? "Flag: on" : "Flag: off", GREY, () -> flagMode = !flagMode);
        button(g, 68, 172, 52, "New", BLUE, this::reset);
    }

    @Override
    protected void tap(double x, double y, int mouseButton) {
        int cx = (int) Math.floor((x - OX) / CELL), cy = (int) Math.floor((y - OY) / CELL);
        if (mouseButton == 1 && cx >= 0 && cy >= 0 && cx < SIZE && cy < SIZE) click(cy * SIZE + cx, true);
    }
}
