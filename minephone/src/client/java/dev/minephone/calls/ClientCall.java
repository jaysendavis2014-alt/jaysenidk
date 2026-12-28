package dev.minephone.calls;

import dev.minephone.client.Notify;
import dev.minephone.networking.ClientNet;
import dev.minephone.networking.Payloads;
import dev.minephone.screen.PhoneScreen;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;

import java.util.UUID;

public final class ClientCall {
    public static int state = Payloads.ENDED;
    public static UUID peer;
    public static String name = "", info = "";
    public static long since;
    private static int ticks;

    public static boolean busy() { return state != Payloads.ENDED; }

    public static void dial(UUID target) {
        Minecraft mc = Minecraft.getInstance();
        if (busy()) {
            mc.gui.setScreen(new CallScreen());
        } else if (!ClientNet.serverHasPhone()) {
            Notify.toast("Call failed", "Server has no phone");
        } else {
            send(Payloads.DIAL, target);
        }
    }

    public static void send(int action, UUID target) {
        ClientPlayNetworking.send(new Payloads.CallAction(action, target));
    }

    public static void status(Minecraft mc, Payloads.CallStatus s) {
        state = s.state();
        peer = s.peer();
        if (!s.name().isEmpty()) name = s.name();
        info = s.info();
        since = Util.getMillis();
        if (state == Payloads.ACTIVE) VoiceAudio.start();
        if (state == Payloads.ENDED) {
            VoiceAudio.stop();
            Notify.toast("Call", info);
            if (mc.gui.screen() instanceof CallScreen screen) screen.onClose();
            return;
        }
        if (state == Payloads.INCOMING) Notify.toast("Incoming call", name + " (open your phone)");
        if (mc.gui.screen() == null || mc.gui.screen() instanceof PhoneScreen) mc.gui.setScreen(new CallScreen());
    }

    public static void tick(Minecraft mc) {
        if (state == Payloads.INCOMING && ++ticks % 30 == 0) Notify.beep(1.8f);
    }

    public static void reset() {
        state = Payloads.ENDED;
        VoiceAudio.stop();
    }
}
