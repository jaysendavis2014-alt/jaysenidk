package dev.minephone.settings;

import dev.minephone.screen.PhoneScreen;
import dev.minephone.screen.TextField;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class AiSettingsScreen extends PhoneScreen {
    private final TextField url = new TextField("API URL", 200);
    private final TextField model = new TextField("Model", 80);
    private final TextField key = new TextField("API key", 300);
    private String status = "";

    public AiSettingsScreen() {
        super("AI setup");
        url.value = PhoneSettings.data().apiUrl;
        model.value = PhoneSettings.data().apiModel;
        key.value = PhoneSettings.data().apiKey;
        key.secret = true;
    }

    @Override
    protected void drawApp(GuiGraphicsExtractor g) {
        text(g, "Chat completions URL", 10, 30, textColor());
        field(g, url, 10, 41, 110);
        text(g, "Model", 10, 64, textColor());
        field(g, model, 10, 75, 110);
        text(g, "Key (ctrl+v to paste)", 10, 98, textColor());
        field(g, key, 10, 109, 110);
        button(g, 10, 134, 110, "Save", GREEN, this::submit);
        g.centeredText(font, status, W / 2, 156, GREEN);
        text(g, "Key is saved as plain", 10, 172, 0xFF888888);
        text(g, "text on your PC", 10, 182, 0xFF888888);
    }

    @Override
    protected void submit() {
        PhoneSettings.data().apiUrl = url.value.trim();
        PhoneSettings.data().apiModel = model.value.trim();
        PhoneSettings.data().apiKey = key.value.trim();
        PhoneSettings.save();
        status = "Saved";
    }
}
