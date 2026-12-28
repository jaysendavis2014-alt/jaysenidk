package dev.minephone.apps;

import dev.minephone.screen.PhoneScreen;
import dev.minephone.settings.PhoneSettings;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Util;

import java.util.Arrays;
import java.util.List;

/** Games ship inside the jar; installing enables them and puts them on the home screen. */
public class AppStoreScreen extends PhoneScreen {
    private PhoneApp installing;
    private long startedAt;

    public AppStoreScreen() { super("App Store"); }

    @Override
    public void tick() {
        if (installing != null && Util.getMillis() - startedAt >= 1000) {
            PhoneSettings.data().installed.add(installing.name());
            PhoneSettings.save();
            installing = null;
        }
    }

    @Override
    protected void drawApp(GuiGraphicsExtractor g) {
        List<PhoneApp> apps = Arrays.stream(PhoneApp.values()).filter(a -> !a.builtIn).toList();
        for (int i = 0; i < apps.size(); i++) {
            PhoneApp app = apps.get(i);
            int y = 30 + i * 36;
            text(g, app.label, 10, y, textColor());
            text(g, fit(app.about, 110), 10, y + 11, 0xFF888888);
            if (app == installing) {
                int done = (int) Math.min(40, (Util.getMillis() - startedAt) * 40 / 1000);
                g.fill(78, y, 118, y + 8, GREY);
                g.fill(78, y, 78 + done, y + 8, GREEN);
            } else if (app.isInstalled()) {
                button(g, 72, y - 4, 48, "Remove", RED, () -> {
                    PhoneSettings.data().installed.remove(app.name());
                    PhoneSettings.save();
                });
            } else {
                button(g, 72, y - 4, 48, "Get", BLUE, () -> {
                    if (installing == null) {
                        installing = app;
                        startedAt = Util.getMillis();
                    }
                });
            }
        }
    }
}
