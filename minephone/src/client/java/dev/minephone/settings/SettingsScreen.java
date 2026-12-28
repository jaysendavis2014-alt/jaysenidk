package dev.minephone.settings;

import dev.minephone.screen.PhoneScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;

public class SettingsScreen extends PhoneScreen {
    public SettingsScreen() { super("Settings"); }

    @Override
    protected void drawApp(GuiGraphicsExtractor g) {
        PhoneSettings.Data d = PhoneSettings.data();
        button(g, 10, 30, 110, d.dark ? "Theme: dark" : "Theme: light", BLUE, () -> {
            d.dark = !d.dark;
            PhoneSettings.save();
        });
        button(g, 10, 50, 110, "Next wallpaper", BLUE, Wallpapers::next);
        button(g, 10, 70, 110, "Alerts: " + (d.notifications ? "on" : "off"), BLUE, () -> {
            d.notifications = !d.notifications;
            PhoneSettings.save();
        });
        g.centeredText(font, "Volume " + d.volume, W / 2, 94, textColor());
        button(g, 10, 90, 24, "-", GREY, () -> volume(-10));
        button(g, 96, 90, 24, "+", GREY, () -> volume(10));
        button(g, 10, 114, 110, "Change keybind", BLUE, () -> open(new KeyBindsScreen(this, minecraft.options)));
        button(g, 10, 134, 110, "AI setup", BLUE, () -> open(new AiSettingsScreen()));
    }

    private void volume(int change) {
        PhoneSettings.Data d = PhoneSettings.data();
        d.volume = Math.max(0, Math.min(100, d.volume + change));
        PhoneSettings.save();
    }
}
