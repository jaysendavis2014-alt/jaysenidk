package dev.minephone.games;

import dev.minephone.screen.PhoneScreen;
import dev.minephone.settings.PhoneSettings;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

public class SnakeScreen extends PhoneScreen {
    private static final int SIZE = 14, CELL = 8, OX = 9, OY = 40;
    private final Deque<Integer> body = new ArrayDeque<>();
    private final Random random = new Random();
    private int dx, dy, nextDx, nextDy, food, ticks;
    private boolean dead;

    public SnakeScreen() {
        super("Snake");
        reset();
    }

    private void reset() {
        body.clear();
        body.add(7 * SIZE + 7);
        dx = nextDx = 1;
        dy = nextDy = 0;
        dead = false;
        placeFood();
    }

    private void placeFood() {
        if (body.size() >= SIZE * SIZE) { dead = true; return; }
        do food = random.nextInt(SIZE * SIZE); while (body.contains(food));
    }

    @Override
    public void tick() {
        if (dead || ++ticks % 4 != 0) return;
        dx = nextDx;
        dy = nextDy;
        int x = body.getFirst() % SIZE + dx, y = body.getFirst() / SIZE + dy;
        int next = y * SIZE + x;
        boolean eats = next == food;
        if (!eats) body.removeLast();
        if (x < 0 || y < 0 || x >= SIZE || y >= SIZE || body.contains(next)) {
            dead = true;
            return;
        }
        body.addFirst(next);
        if (eats) {
            if (body.size() - 1 > PhoneSettings.data().snakeBest) {
                PhoneSettings.data().snakeBest = body.size() - 1;
                PhoneSettings.save();
            }
            placeFood();
        }
    }

    @Override
    protected void drawApp(GuiGraphicsExtractor g) {
        g.fill(OX, OY, OX + SIZE * CELL, OY + SIZE * CELL, 0xFF000000);
        for (int cell : body) square(g, cell, 0xFF4ADE80);
        square(g, food, 0xFFEF4444);
        g.centeredText(font, "Score " + (body.size() - 1) + "  Best " + PhoneSettings.data().snakeBest, W / 2, 160, textColor());
        if (dead) button(g, 35, 176, 60, "Retry", BLUE, this::reset);
        else g.centeredText(font, "Arrows / WASD", W / 2, 180, textColor());
    }

    private void square(GuiGraphicsExtractor g, int cell, int color) {
        int x = OX + cell % SIZE * CELL, y = OY + cell / SIZE * CELL;
        g.fill(x, y, x + CELL - 1, y + CELL - 1, color);
    }

    @Override
    protected boolean press(int k) {
        if (k == GLFW.GLFW_KEY_UP || k == GLFW.GLFW_KEY_W) turn(0, -1);
        else if (k == GLFW.GLFW_KEY_DOWN || k == GLFW.GLFW_KEY_S) turn(0, 1);
        else if (k == GLFW.GLFW_KEY_LEFT || k == GLFW.GLFW_KEY_A) turn(-1, 0);
        else if (k == GLFW.GLFW_KEY_RIGHT || k == GLFW.GLFW_KEY_D) turn(1, 0);
        else return false;
        return true;
    }

    private void turn(int x, int y) {
        if (x != -dx || y != -dy) {
            nextDx = x;
            nextDy = y;
        }
    }
}
