package dev.minephone;

import dev.minephone.networking.Payloads;
import dev.minephone.networking.ServerNet;
import net.fabricmc.api.ModInitializer;

public class MinePhone implements ModInitializer {
    public static final String ID = "minephone";

    @Override
    public void onInitialize() {
        Payloads.register();
        ServerNet.register();
    }
}
