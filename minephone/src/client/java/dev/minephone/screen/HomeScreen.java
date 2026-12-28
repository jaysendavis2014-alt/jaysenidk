package dev.minephone.screen;

import dev.minephone.apps.PhoneApp;
import dev.minephone.messages.MessageStore;
import dev.minephone.networking.ClientNet;
import dev.minephone.settings.PhoneSettings;
import dev.minephone.settings.Wallpapers;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;

import java.util.List;

public class HomeScreen extends PhoneScreen {
    public HomeScreen() { super("MinePhone"); }

    @Override
    protected int background() { return Wallpapers.color(); }

    @Override
    protected void drawBackground(GuiGraphicsExtractor g) { Wallpapers.draw(g, 4, 4, W - 8, H - 8); }

    @Override
    protected int textColor() { return 0xFFFFFFFF; }

    @Override
    protected void drawApp(GuiGraphicsExtractor g) {
        List<PhoneApp> apps = PhoneApp.installed();
        for (int i = 0; i < apps.size(); i++) {
            PhoneApp app = apps.get(i);
            int x = 14 + (i % 3) * 37, y = 30 + (i / 3) * 42;
            g.blit(RenderPipelines.GUI_TEXTURED, app.icon(), x, y, 0f, 0f, 28, 28, 16, 16, 16, 16);
            g.centeredText(font, fit(app.label, 36), x + 14, y + 31, 0xFFFFFFFF);
            if (app == PhoneApp.MESSAGES && MessageStore.unreadTotal() > 0) {
                g.fill(x + 19, y - 3, x + 31, y + 8, RED);
                g.centeredText(font, "" + Math.min(9, MessageStore.unreadTotal()), x + 25, y - 1, 0xFFFFFFFF);
            }
            spot(x, y, 28, 40, () -> open(app.open.get()));
        }
        if (minecraft.level != null && !ClientNet.serverHasPhone()) {
            g.centeredText(font, "Server has no phone", W / 2, H - 26, 0xFFFFDD55);
        }
    }
}
