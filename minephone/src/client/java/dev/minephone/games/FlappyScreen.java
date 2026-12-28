package dev.minephone.games;

import dev.minephone.screen.PhoneScreen;
import dev.minephone.settings.PhoneSettings;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.lwjgl.glfw.GLFW;

import java.util.Random;

public class FlappyScreen extends PhoneScreen {
    private static final int LEFT = 8, RIGHT = 122, TOP = 28, BOTTOM = 200, GAP = 52, PIPE = 18, BIRD_X = 30;
    private final Random random = new Random();
    private float y, speed;
    private int pipeX, gapY, score;
    private boolean running, dead;

    public FlappyScreen() {
        super("Flappy");
        reset();
    }

    private void reset() {
        y = 100;
        speed = 0;
        score = 0;
        running = dead = false;
        newPipe();
    }

    private void newPipe() {
        pipeX = RIGHT;
        gapY = TOP + 15 + random.nextInt(BOTTOM - TOP - GAP - 30);
    }

    private void flap() {
        if (dead) { reset(); return; }
        running = true;
        speed = -3.6f;
    }

    @Override
    public void tick() {
        if (!running || dead) return;
        speed += 0.55f;
        y += speed;
        int before = pipeX;
        pipeX -= 3;
        if (before + PIPE >= BIRD_X && pipeX + PIPE < BIRD_X) score++;
        boolean atPipe = BIRD_X + 7 > pipeX && BIRD_X < pipeX + PIPE;
        if (y < TOP || y + 7 > BOTTOM || (atPipe && (y < gapY || y + 7 > gapY + GAP))) {
            dead = true;
            if (score > PhoneSettings.data().flappyBest) {
                PhoneSettings.data().flappyBest = score;
                PhoneSettings.save();
            }
        }
        if (pipeX + PIPE < LEFT) newPipe();
    }

    @Override
    protected void drawApp(GuiGraphicsExtractor g) {
        g.fill(LEFT, TOP, RIGHT, BOTTOM, 0xFF5BBCE4);
        int from = Math.max(LEFT, pipeX), to = Math.min(RIGHT, pipeX + PIPE);
        if (to > from) {
            g.fill(from, TOP, to, gapY, 0xFF3A9D23);
            g.fill(from, gapY + GAP, to, BOTTOM, 0xFF3A9D23);
        }
        int birdY = Math.max(TOP, Math.min(BOTTOM - 7, (int) y));
        g.fill(BIRD_X, birdY, BIRD_X + 7, birdY + 7, 0xFFFACC15);
        g.centeredText(font, score + "  best " + PhoneSettings.data().flappyBest, W / 2, 32, 0xFFFFFFFF);
        if (!running) g.centeredText(font, "Click or space", W / 2, 150, 0xFFFFFFFF);
        if (dead) g.centeredText(font, "Click to retry", W / 2, 110, 0xFFFFFFFF);
    }

    @Override
    protected void tap(double x, double py, int mouseButton) { flap(); }

    @Override
    protected boolean press(int key) {
        if (key != GLFW.GLFW_KEY_SPACE) return false;
        flap();
        return true;
    }
}
