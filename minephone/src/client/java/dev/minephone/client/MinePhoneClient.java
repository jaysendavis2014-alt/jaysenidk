package dev.minephone.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.minephone.MinePhone;
import dev.minephone.ai.AiClient;
import dev.minephone.calls.CallScreen;
import dev.minephone.calls.ClientCall;
import dev.minephone.contacts.ContactStore;
import dev.minephone.messages.MessageStore;
import dev.minephone.networking.ClientNet;
import dev.minephone.screen.HomeScreen;
import dev.minephone.settings.PhoneSettings;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class MinePhoneClient implements ClientModInitializer {
    public static KeyMapping openKey;

    @Override
    public void onInitializeClient() {
        PhoneSettings.load();
        ContactStore.load();
        AiClient.load();
        ClientNet.register();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MinePhone.ID, "main"));
        openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.minephone.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_P, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ClientCall.tick(client);
            while (openKey.consumeClick()) {
                if (client.gui.screen() == null) {
                    client.gui.setScreen(ClientCall.busy() ? new CallScreen() : new HomeScreen());
                }
            }
        });
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(MessageStore::load));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
            ClientCall.reset();
            MessageStore.clear();
        }));
    }
}
