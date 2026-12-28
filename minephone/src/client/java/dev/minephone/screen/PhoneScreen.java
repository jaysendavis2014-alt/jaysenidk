package dev.minephone.screen;

import dev.minephone.client.MinePhoneClient;
import dev.minephone.settings.PhoneSettings;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** Phone frame, scaling, open animation, home bar, buttons and text input. */
public abstract class PhoneScreen extends Screen {
    public static final int W = 130, H = 230;
    public static final int BLUE = 0xFF3B82F6, GREEN = 0xFF22A35A, RED = 0xFFDC3B3B, GREY = 0xFF6B7280;

    private record Spot(int x, int y, int w, int h, Runnable action) {}

    private final List<Spot> spots = new ArrayList<>();
    private final long openedAt = Util.getMillis();
    private float scale = 1;
    private int left, top;
    protected TextField focus;

    protected PhoneScreen(String title) {
        super(Component.literal(title));
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        scale = Math.min(1.5f, Math.min((width - 10f) / W, (height - 10f) / H));
        float t = Math.min(1f, (Util.getMillis() - openedAt) / 200f);
        float ease = 1 - (1 - t) * (1 - t);
        left = Math.round((width - W * scale) / 2);
        top = Math.round((height - H * scale) / 2 + (1 - ease) * 40);

        spots.clear();
        g.pose().pushMatrix();
        g.pose().translate(left, top);
        g.pose().scale(scale, scale);
        g.fill(0, 0, W, H, 0xFF050505);
        g.fill(4, 4, W - 4, H - 4, background());
        drawBackground(g);
        g.fill(W / 2 - 18, 4, W / 2 + 18, 10, 0xFF050505);
        g.centeredText(font, getTitle().getString(), W / 2, 16, textColor());
        drawApp(g);
        g.fill(W / 2 - 22, H - 11, W / 2 + 22, H - 8, textColor());
        spot(W / 2 - 30, H - 16, 60, 14, () -> open(new HomeScreen()));
        g.pose().popMatrix();
    }

    protected int background() { return PhoneSettings.data().dark ? 0xFF15171C : 0xFFECEEF2; }
    protected int textColor() { return PhoneSettings.data().dark ? 0xFFFFFFFF : 0xFF111111; }
    protected void drawBackground(GuiGraphicsExtractor g) {}
    protected abstract void drawApp(GuiGraphicsExtractor g);

    public void open(Screen screen) { minecraft.gui.setScreen(screen); }

    protected void spot(int x, int y, int w, int h, Runnable action) {
        spots.add(new Spot(x, y, w, h, action));
    }

    protected void button(GuiGraphicsExtractor g, int x, int y, int w, String label, int color, Runnable action) {
        g.fill(x, y, x + w, y + 16, color);
        g.centeredText(font, fit(label, w - 4), x + w / 2, y + 4, 0xFFFFFFFF);
        spot(x, y, w, 16, action);
    }

    protected void text(GuiGraphicsExtractor g, String s, int x, int y, int color) {
        g.text(font, s, x, y, color, false);
    }

    protected void field(GuiGraphicsExtractor g, TextField f, int x, int y, int w) {
        g.fill(x, y, x + w, y + 16, focus == f ? BLUE : GREY);
        g.fill(x + 1, y + 1, x + w - 1, y + 15, 0xFF000000);
        String shown = f.secret ? "*".repeat(f.value.length()) : f.value;
        while (font.width(shown) > w - 12) shown = shown.substring(1);
        if (f.value.isEmpty() && focus != f) text(g, fit(f.hint, w - 8), x + 4, y + 4, 0xFF888888);
        else text(g, shown + (focus == f ? "_" : ""), x + 4, y + 4, 0xFFFFFFFF);
        spot(x, y, w, 16, () -> focus = f);
    }

    protected String fit(String s, int w) {
        if (font.width(s) <= w) return s;
        while (!s.isEmpty() && font.width(s + "..") > w) s = s.substring(0, s.length() - 1);
        return s + "..";
    }

    protected List<String> wrap(String s, int w) {
        List<String> lines = new ArrayList<>();
        for (String paragraph : s.split("\n")) {
            String rest = paragraph;
            while (font.width(rest) > w) {
                int cut = 1;
                while (cut < rest.length() && font.width(rest.substring(0, cut + 1)) <= w) cut++;
                int space = rest.lastIndexOf(' ', cut);
                if (space > 0) cut = space;
                lines.add(rest.substring(0, cut));
                rest = rest.substring(cut).stripLeading();
            }
            lines.add(rest);
        }
        return lines;
    }

    /** x and y are phone coordinates. Only called when no button was hit. */
    protected void tap(double x, double y, int mouseButton) {}
    protected void submit() {}
    protected void scroll(int amount) {}
    protected boolean press(int key) { return false; }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        double x = (event.x() - left) / scale, y = (event.y() - top) / scale;
        focus = null;
        if (event.button() == 0) {
            for (int i = spots.size() - 1; i >= 0; i--) {
                Spot s = spots.get(i);
                if (x >= s.x && x < s.x + s.w && y >= s.y && y < s.y + s.h) {
                    s.action.run();
                    return true;
                }
            }
        }
        tap(x, y, event.button());
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (scrollY != 0) scroll(scrollY > 0 ? -1 : 1);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (focus != null && key != GLFW.GLFW_KEY_ESCAPE) {
            boolean ctrl = (event.modifiers() & (GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SUPER)) != 0;
            if (key == GLFW.GLFW_KEY_BACKSPACE && !focus.value.isEmpty()) {
                focus.value = focus.value.substring(0, focus.value.length() - 1);
            } else if (key == GLFW.GLFW_KEY_V && ctrl) {
                focus.insert(minecraft.keyboardHandler.getClipboard());
            } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                submit();
            }
            return true;
        }
        if (press(key)) return true;
        if (MinePhoneClient.openKey.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (focus == null) return false;
        focus.insert(new String(Character.toChars(event.codepoint())));
        return true;
    }
}
